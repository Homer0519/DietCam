2026 AI Vibe Coding 大赛
主办单位 | 香港中文大学（深圳）人文社科学院跨文化交流学科部

2026 AI Vibe Coding Competition
Presented by the Division of Intercultural Communication
School of Humanities and Social Science
The Chinese University of Hong Kong, Shenzhen

---

# DietCam · 拍一张照片，记下这一顿 / Snap a photo, log the meal

用手机拍一张照片、或打一行字 → 交给你**自己的**视觉大模型，分析出食物、热量与蛋白质/碳水/脂肪 → 结果**落盘归档**成文件，需要时再翻出来看。

**照片和分析结果不进聊天上下文。** 大多数「拍照问 AI」的方案会把每张照片都塞进对话，聊几天上下文就爆了；这个项目反过来——只落盘，主动去取。

Snap a photo or type a line, and **your own** vision model turns it into food, calories, protein, carbs and fat — then writes the result **to files on disk** for you to look up later.

**None of it goes into a chat context.** Most "ask AI about a photo" setups push every picture into the conversation, which blows up within days. DietCam inverts that: results are archived as files and fetched only when asked.

**直接下载 / Download:** https://github.com/Homer0519/DietCam/releases/latest/download/DietCam.apk
（这条地址永远指向最新版，可以直接转发或印成二维码。This link always points at the newest build — safe to forward or print as a QR code.）

---

## 为谁解决什么问题 / Who it's for, what it solves

**写给这几类人：**

- **大学生、研究生**：一天三顿在食堂、外卖、便利店之间切换，没耐心一顿一顿查卡路里。
- **想减脂或增肌、但记账撑不过三天的人**：传统 App 要搜菜名、称重量、选份量，一分钟的事拖成五分钟。
- **食堂外卖党**：饭菜没有营养成分表，查不到数据，只能靠手感估。
- **已经在用 AI 聊天、但被上下文劝退的人**：每张照片都进对话，聊几天就爆，还得手动删。
- **不愿意把饭照交给第三方的人**：本地模式下，照片一秒都不离开手机。

**问题在哪：** 记录饮食的门槛不在「想知道自己吃了多少」，而在「填一条记录太麻烦」。麻烦一次，第二天就不记了。

**怎么解决：** 把记录压到一次快门或一句话。模型负责认食物、估份量、算数字；程序负责把数字写进当天的文件。看的时候反过来——日历、回忆、聊天指令、模型工具，需要才取。

**Who it's for:**

- **Students** juggling canteen, delivery and convenience-store food, with no patience for calorie lookups three times a day.
- **Anyone cutting or bulking who has never lasted three days with a food diary.** Classic apps ask you to search a dish, weigh it, pick a portion — a one-minute thought becomes a five-minute chore.
- **People who eat canteen and takeout food**, where there is no nutrition label to copy from and everything has to be eyeballed.
- **People already using a chat AI but defeated by context limits**, where every photo lands in the conversation and has to be deleted by hand.
- **People who don't want to hand their meal photos to a third party.** In local mode the picture never leaves the phone.

**The real problem:** logging food is hard not because people don't want the numbers, but because every entry costs too much effort. One annoying entry and the diary dies the next day.

**The fix:** shrink an entry to one shutter press or one sentence. The model identifies the food, estimates the portion, does the arithmetic; the app writes the result into that day's file. Reading works the other way round — calendar, memories, chat commands, model tools — fetched only when you need them.

---

## 怎么用 / How to use

**1. 下载安装 / Install**

下载上面的 APK 直接装。系统要求 Android 8.0（API 26）及以上。

Grab the APK above. Requires Android 8.0 (API 26) or newer.

**2. 首次打开，选运行方式 / Pick a mode on first launch**

两种模式二选一：连自己的 AstrBot（照片存自己的服务器），或本地模式（照片和记录只在这台手机上）。装好之后随时能在「设置」最上方切换，**两种模式界面完全一样**。

Choose one: your own AstrBot server, or local mode. You can switch later in Settings — **the UI is identical either way**.

**3. 填模型接口 / Point it at a model**

填一个 OpenAI 兼容的视觉模型接口：地址、模型名、API Key（形如 `<你的模型 API Key>`）。

Enter any OpenAI-compatible vision endpoint: base URL, model name, and your key (`<你的模型 API Key>`).

**4. 拍照或打字 / Shoot or type**

按快门 → 画面定格，确认或重拍 → 分析结果出来，同时写进当天的记录。不想拍照就直接打一行字。

Hit the shutter, confirm or retake, and the analysis lands in today's records. No photo? Type a line instead.

### 模式一：连 AstrBot / Mode 1 — with AstrBot

照片和记录写在**你自己的服务器**上，手机只留一份缩略图缓存；好处是换手机数据还在，还能在聊天里查。

Photos and records live on **your own server**; the phone keeps only a thumbnail cache. Data survives a phone swap, and you can ask about it in chat.

1. 把 `astrbot_plugin_diet/` 整个目录放进 AstrBot 的 `data/plugins/`，重载插件。
2. 在 WebUI 插件配置里填 `base_url`、`model`、`hmac_secret`（自己定一个随机串）。
3. WebUI → 设置 → API Key，权限**勾选 `plugin`**，复制 `abk_...`
   > 这是 **AstrBot 自己的钥匙**，不是模型的 key。模型的 key 填在插件配置里。
4. App 里填「服务器地址 / AstrBot API Key / 签名密钥」。

详细步骤见 [docs/部署指南.md](docs/部署指南.md)。

**聊天指令 / Chat commands**

| 指令 | 结果 · What you get |
| --- | --- |
| `/饮食` | 今天的日报 · today's summary |
| `/饮食 昨天` | 昨天（也认「前天」）· yesterday (also "the day before") |
| `/饮食 2026-06-27` | 指定日期（`6-27` 也认）· a specific date |
| `/饮食 本周` · `/饮食 最近14天` · `/饮食 本月` | 区间汇总（含日均）· range totals with a daily average |
| `/饮食 清理` · `/饮食 清理全部` | 清理没有记录引用的孤儿照片 · clean up orphaned photos |
| `/饮食状态` | 插件状态、数据目录、今日记录数 · plugin status, data dir, today's count |

**让模型自己查 / Let the model look it up**

插件注册了三个**只读**工具，在聊天里直接问就行：

| 工具 | 能回答 · Answers |
| --- | --- |
| `diet_query_day` | 「我今天吃了多少」「昨天晚饭是什么」· "how much did I eat today?" |
| `diet_query_range` | 「这周蛋白质够吗」「本月日均热量」· "enough protein this week?" |
| `diet_search` | 「上次吃鸡翅是什么时候」· "when did I last have wings?" |

> 只有模型真的调用了工具，那一小段查询结果才会进入对话上下文；日常拍照记录依旧是纯文件落盘，不产生任何聊天消息。
>
> Only when the model actually calls a tool does that small result enter the conversation. Routine logging stays pure file I/O and produces no chat messages at all.

### 模式二：本地模式 / Mode 2 — local

App 内直接调模型，**不需要 AstrBot，也没有任何中转服务器**。照片和记录全部只在这台手机上，换手机或卸载就没了。

The app calls the model itself — **no AstrBot, no relay server**. Photos and records stay on this phone only, so they disappear with an uninstall or a new device.

- 地址写到 `/v1` 就行，程序自动补 `/chat/completions`。
- 模型名称点「拉取模型列表」直接从接口拉下来挑，不用手打。
- 模型必须能看图：`qwen2.5-vl` / `gpt-4o` / `glm-4v` 这类。

Base URL up to `/v1` is enough — the app appends `/chat/completions`. Tap "fetch models" to pick the name from the endpoint instead of typing it. The model has to be able to see images.

---

## 用到的 AI 工具与人工参与 / AI tools used and human contribution

| 谁 / Who | 干了什么 / What |
| --- | --- |
| **AI 编程智能体**（DeepSeek Harness 的编码智能体）/ AI coding agent | 绝大部分代码实现：Compose 界面、本地模式直连模型、AstrBot 插件、构建与发版脚本、文档。/ Most of the implementation: the Compose UI, direct model calls in local mode, the AstrBot plugin, build and release scripts, docs. |
| **人 / Human** | 提需求、真机测试、发现 bug 并描述现象、做产品取舍、决定发版节奏。/ Requirements, testing on real hardware, finding bugs and describing the symptoms, product trade-offs, release cadence. |

**人定的约束，智能体去落地。** 这些不是 AI 自己「想」出来的方向，而是人先立规矩：

- 「照片和记录不许进聊天上下文」→ 落成 `photos/` + `records/*.jsonl` 的纯文件归档，聊天里只有模型主动调用工具时才取一小段。
- 「两种后端界面必须完全一样」→ 落成同一套 Compose 界面 + 可切换的后端实现。
- 「本地模式下数据一秒都不能离开手机」→ 落成 App 内直连模型、不经过任何中转。

**AI 写的代码不能保证一次就对。** 界面状态刷新、拍照方向、不同 Android 版本的权限行为这类问题，都是人在真机上用出来的，再把现象描述给智能体去修。每一处改动都要经过构建、装到真机上跑一遍才发版。

**人还负责取舍。** 哪些功能值得做、哪些先不做、「记录一条要几秒」这条线画在哪，都是人定的，不是代码写起来顺手就加。

**没有隐瞒已有工作：本项目自 2026-09-11 起持续开发，参赛版本是 v2.8.2，未基于任何现成模板换皮。** 用到的第三方依赖都是公开的常规库（Jetpack Compose、OkHttp、AstrBot），在构建配置里可以逐条查到。开发期间有过两次外部协助，一并交代：一次独立的代码走查（132 行，逐条回代码核对后全部是真实缺陷，已修），以及两位真实试用者的反馈（见「用户反馈与改进」）。

**Human constraints, agent execution.** These were rules a person set first, not ideas the AI invented:

- "Photos and records must never enter the chat context" → implemented as flat-file archiving (`photos/`, `records/*.jsonl`), with chat seeing only the slice a tool call returns.
- "Both backends must share one identical UI" → one Compose screen set over a switchable backend interface.
- "In local mode data must not leave the phone at all" → the app calls the model directly, with no relay in between.

**AI-written code is not right on the first try.** State refresh, camera orientation, permission behaviour across Android versions — a human hits those on a real phone and describes the symptom so the agent can fix it. Every change is built and run on device before it ships.

**A human also sets the trade-offs.** Which features are worth building, which wait, and where "one entry must take seconds, not minutes" draws its line — those are human calls, not whatever was convenient to code.

**No prior work is hidden: development began on 2026-09-11 and the submitted build is v2.8.2.** It is not a reskinned template and not someone else's project renamed. The third-party pieces are ordinary public libraries (Jetpack Compose, OkHttp, AstrBot), each visible in the build configuration. Two pieces of outside help are disclosed as well: an independent code review (132 lines, every finding traced back to real code and fixed), and feedback from two real testers.

---

## 用户反馈与改进 / User feedback and improvements

<!--
要填什么 / What to fill in:
1. 称呼：换成真实试用人（可匿名，如「同学 A」），并确认对方同意公开这句原话。
2. 引号内：放用户原话，不润色、不替对方总结，错别字也可以留着。
3. 「我们做了什么」：写具体改动——改了哪个行为、对应哪个文件或哪次提交。
4. 至少两条，两条都必须是真的；没收到原话之前保持空白，不要虚构。
5. 中英两版一起填；英文那句保留对方原意即可，不必逐字直译。
-->

下面的原话来自真实试用者，未经润色；改了什么、对应哪一行，也一并写出来。

The quotes below come from real testers, unedited. What changed, and where, is spelled out with each one.

### 反馈 1 · 试用者 A（已获同意公开原话） / Feedback 1 · Tester A (permission given)

> 「花里胡哨的功能：1.加运动」
>
> 「如果不会跟手机连通的话 那你直接让用户输入他的运动情况就行」「如果会的话你直接联华为运动健康」
>
> 「就是你可以搞一个放纵餐进度」「给用户选择每几天可以吃一顿放纵餐」

**我们做了什么 / What we changed**

**运动走「说一句就行」，不走手机直连。** 他把两条路都摆出来了，我们挑了第二条：输入框里打「跑了五公里」或「练了一小时腿」，模型按 `MET × 体重 × 小时` 估算消耗，主页多一行「运动消耗」，并算出「净摄入 = 吃进去 − 运动消耗」。运动记录和饮食记录写在同一个 `records/<日期>.jsonl` 里，靠 `kind` 字段区分，导出、日历、查询都不用改（运动提示词在 `astrbot_plugin_diet/main.py:204`，`/exercise` 与 `/exercise_stream` 在 `main.py:1260` 起；App 侧一行净摄入在 `android/app/src/main/java/com/dietcam/app/HomeScreen.kt:240`）。

没做华为运动健康直连，理由不是「懒得做」：Android 上没有公开的健康数据接口，Health Connect 是另一套、要单独授权并按机型适配，为一个可选数据源把权限面撑大不划算。他那句「不会连的话就直接让用户输入」，正好给了这个取舍一个台阶。

**放纵餐做成倒计时，不做计数器。** 设置里填「隔几天放纵一次」，主页只留一行倒计时；到那天写「今天就是放纵日，放心吃 🎉」，吃完点一下「今天放纵了，从现在重新计时」（`HomeScreen.kt:266` 起的卡片、`LocalDietApi.kt:644` 的同口径计算、插件端对应路由）。刻意不做「本月放纵 N 次」这种数字——它会变成每天都要看一眼的焦虑项，而这个功能的用处只是「知道自己没跑偏」。

**Exercise is a sentence, not a sensor.** He offered both routes; we took the second. Type "ran 5 km" and the model estimates burn as `MET × weight × hours`; the home screen gains an exercise line and a net-intake figure. Exercise rows live in the same `records/<date>.jsonl` as meals, distinguished by a `kind` field, so export, calendar and queries needed no changes.

Huawei Health integration was deliberately skipped: Android exposes no open health-data API for it, Health Connect is a separate permission surface with per-device quirks, and widening the permission footprint for an optional data source is a bad trade. His "if you cannot connect, just let the user type it" is exactly the escape hatch that made this easy to decide.

**The cheat meal is a countdown, not a counter.** Set "one every N days"; home shows a single countdown line, says "today is the cheat day, enjoy 🎉" when it lands, and one tap restarts the clock. No "N cheat meals this month" tally on purpose — that turns a reassurance into a daily guilt number.

### 反馈 2 · 试用者 B / Feedback 2 · Tester B

> 「把 apikey 隐藏掉」

（同一条消息的后半句是建议把它做成收费服务，这里只引前半句——后半句为什么没做，下面单独说，不含糊过去。）

**我们做了什么 / What we changed**

**「把 apikey 隐藏掉」这条照做了，而且它本来就该是这样。** App 里从头到尾没有装着任何人的长期密钥：本地模式下地址和 Key 是使用者自己在设置里填的，只存在这台手机上；AstrBot 模式下 Key 在插件配置里，App 手里只有一串 `abk_` 开头的接口凭据。两者都不写进安装包，也不经过任何中转服务器——没有一台作者的机器在中间转发，自然也没有可偷的 Key。

**插件那端的接口不是拿 Key 裸奔。** App 每次请求带的是 `exp.hmac_sha256(secret, exp)` 签出来的临时令牌，5 分钟就过期（`astrbot_plugin_diet/main.py` 的鉴权段）。抓包抓到的是一个很快就作废的串，不是长期密钥。

**这句话实际换来的是一次全仓密钥审计。** 参赛前把工作树、38 次提交、565 个 git 对象全扫了一遍：真实密钥 0 个；但清掉了一个 147 KB 的历史备份包 `dist/DietCam-repo.bundle` —— 那是历史重写之前的完整备份，里面装着签名密钥库和明文口令，整目录打包就会把它一起交出去（详见 `合规自查.md` 的 H-1）。顺带给插件加了一条启动告警：`hmac_secret` 还是默认值就提醒改，但不当场报错——否则等于把已经在用的部署弄坏（v1.3.4）。

**后半句没做，这里写清楚为什么。** 没加付费按钮，App 和插件到现在都是免费的，插件是 AGPL 开源。理由很朴素：这本来是自己做着用的小工具，先让它有人愿意用，比先想怎么收钱要紧；而且参赛要求作品不能有付费墙。哪天真要做，也不会是往这个 App 里塞一个付费按钮。

**"Hide the API key" — done, and it was the design anyway.** The app ships no one's long-lived key. In local mode the endpoint and key are typed in by the user and stay on that phone; in AstrBot mode the key lives in the plugin config and the app only holds an `abk_` API credential. Neither goes into the APK, and no relay server sits in between — there is no author machine to steal a key from.

**The plugin API is not a bare key on the wire.** Each request carries a short-lived token signed as `exp.hmac_sha256(secret, exp)`, valid for five minutes. A captured request is worthless shortly after.

**What this remark actually bought was a repo-wide secret audit.** Before submitting, the working tree, all 38 commits and 565 git objects were scanned: zero real secrets. But one 147 KB historical bundle (`dist/DietCam-repo.bundle`) was deleted — a pre-rewrite backup that carried the signing keystore and a plaintext password, and would have been shipped by any "zip the folder" upload. A startup warning was also added for a default `hmac_secret` — a warning, not a hard failure, because failing loudly would break deployments already running.

**The second half of that suggestion was not built.** No paywall: the app and plugin are free, the plugin AGPL-licensed. The reason is plain — this started as a small tool for personal use, and being useful to someone comes before figuring out how to charge for it; the competition also forbids paywalls. If it ever changes, it will not be by bolting a payment button onto this app.

---

## 功能表 / Features

| 功能 / Feature | 说明 · What it does |
| --- | --- |
| 📷 拍照记一餐 / Photo a meal | 快门后画面定格，可确认或重拍；原图另存一份到手机相册。<br>Frame freezes after the shutter so you can confirm or retake; the original also goes to your gallery. |
| ⌨️ 打字记一餐 / Type a meal | 不想拍照就直接写「中午吃了一碗牛肉面」。<br>Skip the camera and write "had a bowl of beef noodles at noon". |
| 🏃 记录运动 / Log a workout | 描述一句（如「晚上慢跑了 5 公里」），自动估算时长、强度与消耗热量。<br>Describe it — "ran 5 km tonight" — and it estimates duration, intensity and calories burned. |
| 🎯 每日目标 / Daily goals | 填身高体重按 Mifflin-St Jeor 推算，也可以手动改。<br>Enter height and weight for a Mifflin-St Jeor estimate, or set the numbers yourself. |
| 🍰 放纵日 / Cheat-day countdown | 设个间隔（比如 7 天），主页显示倒计时，到那天提醒你放松一次。<br>Pick an interval (say, every 7 days); the home screen counts down and nudges you to relax when it lands. |
| 📅 日历 / Calendar | 有记录的日子带圆点，点开看当天吃了什么。<br>Days with records get a dot; tap one to see what you ate. |
| 🕘 回忆 / Memories | 最近 7 / 30 / 90 天串成时间线。<br>Your last 7 / 30 / 90 days as one timeline. |
| ✏️ 手动改餐次 / Fix a meal slot | 早饭记成午饭了？直接改，不用删掉重记。<br>Logged breakfast as lunch? Change the slot instead of deleting and redoing it. |
| 🔁 重新分析 / Re-analyze | 换了模型或模型看走眼，可以重新分析，并显示改动前后的差异。<br>Switched models, or the model misread the plate? Re-run it and see a before/after diff. |
| 💬 聊天里查 / Ask in chat | 装了 AstrBot，直接问「帮我看看这周碳水是不是偏高」。<br>With AstrBot installed: "how's my carb intake this week?" |

首页进度环显示**当日摄入 / 目标**；有运动时会多一行「运动消耗 X 千卡 · 净摄入 Y」。

The home ring shows **today's intake against your target**; on days with a workout it adds a line for calories burned and net intake.

---

## 两种用法对比 / Two ways to run it

| | 连 AstrBot / With AstrBot | 本地模式 / Local mode |
| --- | --- | --- |
| 需要 AstrBot · AstrBot required | 需要 / Yes | **不需要 / No** |
| 照片和记录在哪 · Where data lives | AstrBot 服务器，手机留一份缩略图缓存 / Your AstrBot server; the phone keeps a thumbnail cache | 全部在这台手机上 / Entirely on this phone |
| 适合谁 · Best for | 自己用，想在聊天里 `/饮食` 查 / Your own setup, when you want to query it in chat | 给朋友用，或只想自己记账 / Handing it to a friend, or keeping it private |
| 换模式后数据 · After switching | 数据不互通 / Data does not carry over | 数据不互通 / Data does not carry over |

安装后在「设置」最上方切换，**两种模式界面完全一样**，随时可换，但数据不互通。

Switch at the top of Settings. **Both modes look and work identically**, and you can switch any time — but the data does not migrate.

---

## 我的数据在哪 / Where your data lives

**连 AstrBot 时**（默认在服务器的 `data/plugin_data/astrbot_plugin_diet/`）：

```
photos/2026-06-27/143210_a1b2c3d4.jpg   归档照片 / the archived photo
records/2026-06-27.jsonl                当天记录，一行一条 JSON / the day's records, one JSON per line
state.json                              目标、身体档案、放纵日设置 / goals, body profile, cheat-day setting
```

**本地模式时**：全在手机 App 私有目录 `diet/` 下，同样的结构。**卸载即清空，注意自行备份。**

纯文字记录不产生照片，在 JSONL 里表现为 `photo` 为空、`source` 为 `app-text`、`note` 保留原始描述。

分析失败或中途中断的照片会被**立刻删掉**；删记录时也会顺带清理当天遗留的孤儿照片——`records/` 和 `photos/` 基本保持一一对应，也可以用 `/饮食 清理全部` 手动收尾。

**Local mode:** the same layout, under the app's private `diet/` directory. **Uninstalling wipes it — back it up yourself.**

Text-only entries produce no photo: `photo` is empty, `source` is `app-text`, and `note` keeps what you wrote.

Photos that fail or get interrupted mid-analysis are **deleted immediately**, and removing a record cleans up any orphaned photo for that day. `records/` and `photos/` stay roughly one-to-one; `/饮食 清理全部` is the manual sweep.

---

## 隐私 / Privacy

- 照片与记录只存在**你自己的服务器**或**你自己的手机**上。项目没有任何自己的后端服务，作者看不到你的数据。
- **有一点必须说清楚**：分析这一步，照片**一定会发给你自己填的那个模型服务商**——那是你自己的 API Key、你自己选的供应商。所以「不离开设备」指的是**不经过作者、也不经过任何第三方中转**，不是「连模型都不发」。介意的话就选一个你信得过的服务商，或者用本地部署的模型。
- 本地模式下数据不离开设备；连 AstrBot 时数据只在你和设备之间传输，建议放在 HTTPS 反代之后。
- 上传接口除了 API Key，还要求一个 HMAC 签名的时效令牌，5 分钟过期。
- 没有埋点、没有统计 SDK、没有第三方分析服务；App 里没有广告，也没有内购。

- Photos and records live only on **your own server** or **your own phone**. The project runs no backend of its own — the author cannot see your data.
- **One thing must be said plainly:** to analyse a photo it **is** sent to the model provider you configured — your own API key, your own chosen vendor. "Never leaves the device" means *no relay through the author or any third party*, not "the model never sees it". If that bothers you, pick a provider you trust, or run a model locally.
- In local mode data never leaves the device. With AstrBot it moves only between you and your server; put it behind an HTTPS reverse proxy.
- Beyond the API key, the upload endpoint requires an HMAC-signed, time-limited token that expires in five minutes.
- No telemetry, no analytics SDK, no third-party tracking. No ads in the app, and no in-app purchases.

---

## 常见问题 / FAQ

**要钱吗？ / Does it cost anything?**

App 本身完全免费、无广告、无内购。分析用的模型接口是你自己的——本地跑不要钱，用云端按你自己的账单。

The app itself is completely free, with no ads and no in-app purchases. The model endpoint is yours: running it locally costs nothing, and a cloud endpoint bills to your own account.

**照片会传到哪？ / Where do photos go?**

连 AstrBot 时传到**你自己的服务器**；本地模式时**根本不离开手机**。两种情况下都不经过任何第三方。

With AstrBot they go to **your own server**; in local mode they **never leave the phone**. Neither route passes through a third party.

**换手机数据还在吗？ / What happens if I change phones?**

连 AstrBot 的在（数据在服务器）；本地模式的不在。

With AstrBot, yes — the data is on your server. In local mode, no.

**支持哪些手机？ / Which phones work?**

Android 8.0（API 26）及以上。开发时主要在华为 Mate 50 Pro 上跑。

Android 8.0 (API 26) and up. Day-to-day development ran on a Huawei Mate 50 Pro.

**更新怎么装？ / How do I update?**

App 会自己提示有新版本，点「下载更新」，下完点通知就能装。也可以直接下最新 APK 覆盖安装——**不用卸载，数据保留**。

The app offers new versions itself: tap "download update", then install from the notification. Or just install the latest APK over the old one — **no uninstall needed, your data stays**.

**能看华为运动的数据吗？ / Can it read Huawei Health data?**

暂时不能，见下面「还没做的」。

Not yet — see the roadmap.

---

## 技术栈与仓库结构 / Stack and repo layout

Android 端是 Kotlin + Jetpack Compose，单 Activity、按屏幕拆文件，同一套界面套在两种后端实现上（`DietApi` 连 AstrBot，`LocalDietApi` 在 App 内直连模型）；数据层就是文件——每天一个 `records/YYYY-MM-DD.jsonl`、照片按日期分目录。AstrBot 端是一个 Python 插件（v1.3.3），负责接收手机上传、调用模型分析（支持 SSE 流式返回）、提供聊天指令和三个只读 LLM 工具。全项目没有数据库，也没有作者侧的服务。

The Android app is Kotlin + Jetpack Compose: one activity, a file per screen, and the same UI layered over two backends (`DietApi` for AstrBot, `LocalDietApi` for direct model calls). Storage is plain files — one `records/YYYY-MM-DD.jsonl` per day, photos filed by date. The server side is a Python AstrBot plugin (v1.3.3) that accepts uploads, runs the analysis (with SSE streaming), and exposes chat commands plus three read-only LLM tools. No database anywhere, and no server of the author's own.

```
dietcam/
├─ android/                       Kotlin + Jetpack Compose 客户端 / Android client
│  └─ app/src/main/java/com/dietcam/app/
│     ├─ MainActivity.kt          入口与导航 / entry and navigation
│     ├─ HomeScreen.kt            进度环、今日摄入 / ring and today's intake
│     ├─ CameraScreen.kt          拍照与确认 / capture and confirm
│     ├─ CalendarScreen.kt        日历 / calendar
│     ├─ MemoriesScreen.kt        回忆时间线 / timeline
│     ├─ ProfileScreen.kt         目标与身体档案 / goals and body profile
│     ├─ DietApi.kt               连 AstrBot 的后端 / AstrBot backend
│     ├─ LocalDietApi.kt          本地模式：App 内直连模型 / on-device model calls
│     ├─ PhotoStore.kt · PhotoCache.kt   照片落盘与缩略图缓存 / storage and thumbnails
│     ├─ RecordActions.kt         改餐次、重新分析 / re-slot and re-analyze
│     └─ UpdateChecker.kt         应用内更新 / in-app update
├─ astrbot_plugin_diet/          AstrBot 插件 v1.3.3（Python）
│  ├─ main.py                    指令、LLM 工具、上传与分析 / commands, tools, analysis
│  ├─ _conf_schema.json          插件配置项 / plugin config schema
│  └─ metadata.yaml
├─ docs/                         部署指南、开发与发布 / deploy and release notes
└─ tools/ · .github/             构建与发版脚本 / build and release scripts
```

---

## 还没做的 / Roadmap

- **华为运动健康 / 手表数据接入** —— 还没动工。Huawei Health / watch data import — not started.
- **iOS 客户端** —— 还在计划里。An iOS client — planned.

---

<sub>开发、构建、签名与发版流程见 [docs/开发与发布.md](docs/开发与发布.md)。
Build, signing and release steps: [docs/开发与发布.md](docs/开发与发布.md). 仓库 / Repo: [github.com/Homer0519/DietCam](https://github.com/Homer0519/DietCam).</sub>
