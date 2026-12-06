package com.dietcam.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class DietApiException(
    message: String,
    val statusCode: Int = 0,
    val serverMessage: String = "",
) : Exception(message)

/**
 * 与 AstrBot 上的 astrbot_plugin_diet 插件通信。
 *
 * 请求走 AstrBot 的插件扩展路由 /api/v1/plugins/extensions/ 之下，
 * 用 plugin scope 的 API Key 鉴权，另外附带由共享密钥派生的 X-Diet-Token。
 */
class DietApi(
    private val settings: DietSettings,
    /** 归档照片的本地磁盘缓存目录；为 null 则不缓存。 */
    private val diskCache: File? = null,
) : DietBackend {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .build()

    /** 流式请求要能一直读下去，读超时设为不限制。 */
    private val streamClient: OkHttpClient = client.newBuilder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private fun token(): String {
        val exp = System.currentTimeMillis() / 1000L + 300L
        return exp.toString() + "." + hmacSha256Hex(sanitizeKey(settings.secret), exp.toString())
    }

    private fun endpoint(path: String): String =
        sanitizeUrl(settings.baseUrl).trimEnd('/') +
            "/api/v1/plugins/extensions/astrbot_plugin_diet" + path

    private fun newRequest(url: String): Request.Builder {
        val builder = Request.Builder().url(url).header("X-Diet-Token", token())
        // 用的时候再清一次：以前存坏的设置（key 里夹了换行）也会自愈
        val key = sanitizeKey(settings.apiKey)
        if (key.isNotEmpty()) {
            builder.header("Authorization", "Bearer " + key)
        }
        return builder
    }

    private fun jsonBody(obj: JSONObject) =
        obj.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

    // ------------------------------------------------------------- 基础接口

    override suspend fun health(): JSONObject = withContext(Dispatchers.IO) {
        executeSync(newRequest(endpoint("/health")).get().build())
    }

    /** 主页概览：当日合计、每日目标、记录列表。 */
    override suspend fun summary(date: String?): JSONObject = withContext(Dispatchers.IO) {
        val url = if (date.isNullOrBlank()) {
            endpoint("/summary")
        } else {
            endpoint("/summary") + "?date=" + date
        }
        executeSync(newRequest(url).get().build())
    }

    /** 调整每日目标（存在服务端 state.json）。 */
    override suspend fun updateTargets(targets: Map<String, Double>): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject()
        targets.forEach { (k, v) -> body.put(k, v) }
        executeSync(newRequest(endpoint("/targets")).post(jsonBody(body)).build())
    }

    /** 上传照片做分析；note 会作为补充说明一起交给模型。 */
    suspend fun analyze(file: File, note: String): JSONObject = withContext(Dispatchers.IO) {
        executeSync(newRequest(endpoint("/analyze")).post(multipart(file, note)).build())
    }

    /** 纯文字记录：不拍照，直接描述吃了什么。 */
    suspend fun analyzeText(text: String): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject().put("text", text)
        executeSync(newRequest(endpoint("/analyze_text")).post(jsonBody(body)).build())
    }

    /** 取回归档照片的原始字节。 */
    /**
     * 取归档照片。
     *
     * 照片存在服务器上，但同一张只下一次：拿到之后写进本地磁盘缓存，
     * 以后再显示这条记录就直接读本地，不再消耗流量（也快得多）。
     */
    override suspend fun photoBytes(date: String, name: String): ByteArray = withContext(Dispatchers.IO) {
        val cached = cachedPhoto(date, name)
        if (cached != null && cached.isFile && cached.length() > 0) {
            return@withContext cached.readBytes()
        }
        val url = endpoint("/photo") + "?date=" + date + "&name=" + name
        val bytes = streamClient.newCall(newRequest(url).get().build()).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw DietApiException("取图失败 HTTP " + resp.code, resp.code)
            }
            resp.body?.bytes() ?: ByteArray(0)
        }
        if (bytes.isNotEmpty()) {
            runCatching {
                cached?.parentFile?.mkdirs()
                cached?.writeBytes(bytes)
                trimPhotoCache()
            }
        }
        bytes
    }

    /** 缓存只留最近 200 张，免得日积月累把手机塞满。 */
    private fun trimPhotoCache() {
        val dir = diskCache ?: return
        val files = dir.listFiles()?.filter { it.isFile } ?: return
        if (files.size <= MAX_CACHED_PHOTOS) return
        files.sortedBy { it.lastModified() }
            .take(files.size - MAX_CACHED_PHOTOS)
            .forEach { it.delete() }
    }

    /** 缓存文件路径；未配置缓存目录时返回 null。 */
    private fun cachedPhoto(date: String, name: String): File? {
        val dir = diskCache ?: return null
        if (date.isBlank() || name.isBlank()) return null
        return File(dir, PhotoCache.key(date, name) + ".img")
    }

    /**
     * 把刚拍的照片直接写进磁盘缓存。
     *
     * 这样等会儿在记录详情里打开时，[photoBytes] 直接命中缓存，
     * 不用再为同一张图往服务器拉一次。
     */
    override suspend fun cachePhoto(date: String, name: String, bytes: ByteArray): Unit =
        withContext(Dispatchers.IO) {
            val file = cachedPhoto(date, name) ?: return@withContext
            if (bytes.isEmpty()) return@withContext
            runCatching {
                file.parentFile?.mkdirs()
                file.writeBytes(bytes)
                trimPhotoCache()
            }
            Unit
        }

    /** 清空本地照片缓存（设置页的「清理缓存」用）。 */
    fun clearPhotoCache(): Long {
        val dir = diskCache ?: return 0L
        var freed = 0L
        dir.listFiles()?.forEach { file ->
            freed += file.length()
            file.delete()
        }
        return freed
    }

    override suspend fun records(date: String): JSONObject = withContext(Dispatchers.IO) {
        val url = endpoint("/records") + "?date=" + date
        executeSync(newRequest(url).get().build())
    }

    // --------------------------------------------------------------- 流式

    /**
     * 流式分析照片。
     *
     * 服务端按 SSE 逐步下发模型输出，[onDelta] 会在每收到一段文本时被调用
     * （运行在 IO 线程，调用方自行保证线程安全）。
     * 返回最终解析好的 record。
     */
    override suspend fun analyzeStream(
        file: File,
        note: String,
        onDelta: (String) -> Unit,
    ): JSONObject = withContext(Dispatchers.IO) {
        val request = newRequest(endpoint("/analyze_stream")).post(multipart(file, note)).build()
        try {
            readSse(request, onDelta)
        } catch (e: DietApiException) {
            if (e.serverMessage == NO_STREAM) {
                // 服务端是旧版插件，退回一次性分析
                recordOf(executeSync(newRequest(endpoint("/analyze")).post(multipart(file, note)).build()))
            } else {
                throw e
            }
        }
    }

    /** 流式记录一次运动。 */
    override suspend fun analyzeExerciseStream(
        text: String,
        onDelta: (String) -> Unit,
    ): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject().put("text", text)
        val request = newRequest(endpoint("/exercise_stream")).post(jsonBody(body)).build()
        try {
            readSse(request, onDelta)
        } catch (e: DietApiException) {
            if (e.serverMessage == NO_STREAM) {
                // 旧版插件没有运动接口时，退回一次性
                recordOf(executeSync(newRequest(endpoint("/exercise")).post(jsonBody(body)).build()))
            } else {
                throw e
            }
        }
    }

    override suspend fun cheat(): JSONObject = withContext(Dispatchers.IO) {
        executeSync(newRequest(endpoint("/cheat")).get().build())
    }

    override suspend fun updateCheat(fields: Map<String, Any>): JSONObject =
        withContext(Dispatchers.IO) {
            val body = JSONObject()
            fields.forEach { (key, value) -> body.put(key, value) }
            executeSync(newRequest(endpoint("/cheat")).post(jsonBody(body)).build())
        }

    /** 流式分析一段文字描述。 */
    override suspend fun analyzeTextStream(
        text: String,
        onDelta: (String) -> Unit,
    ): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject().put("text", text)
        val request = newRequest(endpoint("/analyze_text_stream")).post(jsonBody(body)).build()
        try {
            readSse(request, onDelta)
        } catch (e: DietApiException) {
            if (e.serverMessage == NO_STREAM) {
                recordOf(
                    executeSync(
                        newRequest(endpoint("/analyze_text")).post(jsonBody(body)).build()
                    )
                )
            } else {
                throw e
            }
        }
    }

    /** 服务端返回体里取 record，没有就整体返回。 */
    private fun recordOf(json: JSONObject): JSONObject =
        json.optJSONObject("record") ?: json

    private fun multipart(file: File, note: String): MultipartBody {
        val form = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", file.name, file.asRequestBody("image/jpeg".toMediaType()))
        if (note.isNotBlank()) {
            form.addFormDataPart("note", note)
        }
        return form.build()
    }

    /** 读取 SSE 流，直到收到 done 事件。 */
    private fun readSse(request: Request, onDelta: (String) -> Unit): JSONObject {
        streamClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                val text = resp.body?.string().orEmpty()
                val serverMsg = try {
                    JSONObject(text).optString("message")
                } catch (e: Exception) {
                    ""
                }
                throw DietApiException("HTTP " + resp.code + "：" + text.take(300), resp.code, serverMsg)
            }
            val source = resp.body?.source()
                ?: throw DietApiException("服务器没有返回内容")
            val contentType = resp.header("Content-Type").orEmpty()
            if (!contentType.contains("event-stream")) {
                // 服务端不支持流式（旧版插件），退化为一次性读取
                throw DietApiException("服务端未启用流式响应", resp.code, NO_STREAM)
            }
            while (true) {
                val line = source.readUtf8Line() ?: break
                if (!line.startsWith("data:")) continue
                val payload = line.removePrefix("data:").trim()
                if (payload.isEmpty()) continue
                val obj = try {
                    JSONObject(payload)
                } catch (e: Exception) {
                    continue
                }
                when (obj.optString("type")) {
                    "delta" -> onDelta(obj.optString("text"))
                    "done" -> {
                        val record = obj.optJSONObject("record")
                            ?: throw DietApiException("服务端没有返回结果")
                        return record
                    }
                    "error" -> throw DietApiException(
                        obj.optString("message").ifBlank { "分析失败" }
                    )
                }
            }
            throw DietApiException("连接中断，没有收到完整结果")
        }
    }

    // ------------------------------------------------------------ 响应处理

    private fun executeSync(request: Request): JSONObject {
        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val serverMsg = try {
                    JSONObject(text).optString("message")
                } catch (e: Exception) {
                    ""
                }
                throw DietApiException(
                    "HTTP " + response.code + "：" + text.take(300),
                    response.code,
                    serverMsg,
                )
            }
            return try {
                JSONObject(text)
            } catch (e: Exception) {
                throw DietApiException("服务器返回的不是合法 JSON：" + text.take(300))
            }
        }
    }

    // ------------------------------------------------- 档案 / 日历 / 历史

    override suspend fun profile(): JSONObject = withContext(Dispatchers.IO) {
        executeSync(newRequest(endpoint("/profile")).get().build())
    }

    override suspend fun saveProfile(fields: Map<String, Any>): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject()
        fields.forEach { (k, v) -> body.put(k, v) }
        executeSync(newRequest(endpoint("/profile")).post(jsonBody(body)).build())
    }

    override suspend fun calendar(month: String): JSONObject = withContext(Dispatchers.IO) {
        executeSync(newRequest(endpoint("/calendar") + "?month=" + month).get().build())
    }

    override suspend fun history(days: Int, end: String?): JSONObject = withContext(Dispatchers.IO) {
        val url = endpoint("/history") + "?days=" + days +
            if (end.isNullOrBlank()) "" else "&end=" + end
        executeSync(newRequest(url).get().build())
    }

    // ------------------------------------------------------ 单条记录操作

    override suspend fun updateRecord(date: String, id: String, fields: Map<String, Any>): JSONObject =
        withContext(Dispatchers.IO) {
            val body = JSONObject().put("date", date).put("id", id)
            fields.forEach { (k, v) -> body.put(k, v) }
            executeSync(newRequest(endpoint("/record/update")).post(jsonBody(body)).build())
        }

    override suspend fun deleteRecord(date: String, id: String): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject().put("date", date).put("id", id)
        executeSync(newRequest(endpoint("/record/delete")).post(jsonBody(body)).build())
    }

    override suspend fun reanalyzeRecord(date: String, id: String, instruction: String): JSONObject =
        withContext(Dispatchers.IO) {
            val body = JSONObject().put("date", date).put("id", id).put("instruction", instruction)
            executeSync(newRequest(endpoint("/record/reanalyze")).post(jsonBody(body)).build())
        }

    companion object {
        /** 内部标记：服务端不支持流式，调用方应回退到一次性接口。 */
        const val NO_STREAM = "__NO_STREAM__"

        /** 本地图片缓存上限（张）。 */
        private const val MAX_CACHED_PHOTOS = 200

        /** 把底层异常翻译成用户能照着排查的中文提示。 */
        fun friendlyMessage(e: Throwable): String {
            val msg = e.message ?: e.toString()
            val lower = msg.lowercase()
            return when {
                e is DietApiException && e.statusCode == 429 ->
                    "服务器说请求太频繁（HTTP 429）。\n\n等一会儿再试；如果一直这样，多半是账号额度用完了。"

                e is DietApiException && e.statusCode in 500..599 ->
                    "服务器自己出错了（HTTP " + e.statusCode + "）。\n\n" +
                        "这不是手机这边的问题。等几分钟再试；一直这样就换个时间，或换个服务商。\n\n" +
                        "服务端原话：" + (e.serverMessage.ifBlank { msg }).take(160)

                msg.contains("不是合法 JSON") || lower.contains("not a valid json") ->
                    "服务器返回的不是 JSON。\n\n" +
                        "通常意味着地址填错了 —— 那个地址返回的是网页或错误页，不是接口。\n" +
                        "本地模式的地址一般要填到 /v1 为止。\n\n原始内容：" + msg.take(200)

                looksLikeJsonError(lower) ->
                    "服务器返回的内容不是一个完整的 JSON：多半被截断了。\n\n" +
                        "· 地址填错了 —— 本地模式要填到 /v1 为止，例如 https://api.example.com/v1\n" +
                        "· Key 里混进了空格或换行 —— 清空重贴一次，首尾别带空白\n" +
                        "· 这个地址不是模型接口 —— 比如填成了网页地址\n\n" +
                        "原始报错：" + msg.take(200)

                msg.contains("<!DOCTYPE", true) || msg.contains("<html", true) ->
                    "这个地址返回的是一张网页，不是模型接口。\n\n" +
                        "检查地址有没有填成网页地址；本地模式应形如 https://api.example.com/v1。"

                e is DietApiException && e.statusCode == 401 ->
                    "服务器拒绝了这次请求（HTTP 401），Key 没通过验证。\n\n" +
                        "· 本地模式：检查「模型 API Key」有没有填错、有没有把空格或换行一起粘进去\n" +
                        "· AstrBot 模式：到网页端 → 设置 → API Key 重新生成一个，权限里勾上 plugin"

                e is DietApiException && e.statusCode == 403 ->
                    "服务器认出了身份，但不给这个请求放行（HTTP 403）。\n\n" +
                        "· 本地模式：这把 Key 没有调用该模型的权限，或账户余额/额度已经用完\n" +
                        "· AstrBot 模式：这个 API Key 没勾 plugin 权限，新建一个并勾上"

                e is DietApiException && e.serverMessage.contains("unauthorized", true) ->
                    "签名密钥不对（插件返回 unauthorized）。\n\n" +
                        "APP 里的『签名密钥』必须与插件配置里的 hmac_secret 完全一致。"

                e is DietApiException && e.statusCode == 404 ->
                    "这个地址下面没有对应的接口（HTTP 404）。\n\n" +
                        "· 本地模式：地址一般要填到 /v1 为止，例如 https://api.example.com/v1\n" +
                        "· AstrBot 模式：地址应形如 http://你的服务器IP:6185（不要带结尾斜杠），\n" +
                        "  且启动日志里应有『[diet] 已注册 N 个 Web API』"

                e is java.net.UnknownHostException ->
                    "找不到这个地址。\n\n· 检查地址有没有写错（尤其别漏了 http:// 或 https://）\n· 确认手机联网；切到流量再试一次，看是不是 DNS 的问题"

                e is java.net.ConnectException ->
                    "连不上这个地址。\n\n" +
                        "· AstrBot 模式：确认 AstrBot 正在运行，端口（默认 6185）已放行\n" +
                        "· 本地模式：确认模型服务的地址与端口没错，且没有被防火墙挡住"

                e is java.net.SocketTimeoutException ->
                    "等太久没有回应，超时了。\n\n检查网络；也可能是服务端太慢，或者把这个端口限制到了特定 IP。"

                else -> "出错了：" + msg.take(300) + "\n\n如果看不懂这一句，把这段截图发给我。"
            }
        }

        /**
         * JSON 解析失败的各种叫法。
         * 各家的报错文字都不一样（服务端 JS 运行时会给 "Unexpected end of JSON input"，
         * Java 的 org.json 给 "Unterminated object"，模型服务商还可能直接回半截）。
         * 用户看到的是一句天书，所以这里统一认成同一类：返回体不是完整的 JSON。
         */
        private fun looksLikeJsonError(lower: String): Boolean =
            lower.contains("unexpected end of json") ||
                lower.contains("unterminated") ||
                lower.contains("end of input at") ||
                (lower.contains("json") && (lower.contains("at character") || lower.contains("expected")))

        fun hmacSha256Hex(secret: String, message: String): String {
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA256"))
            val bytes = mac.doFinal(message.toByteArray(Charsets.UTF_8))
            val sb = StringBuilder(bytes.size * 2)
            for (b in bytes) {
                val v = b.toInt() and 0xFF
                if (v < 16) sb.append('0')
                sb.append(Integer.toHexString(v))
            }
            return sb.toString()
        }
    }
}