# 语音日历 Agent 后端

这是一个基于 Java Spring Boot 的语音日历后端基础框架。用户可以通过文字或语音和 Agent 交互，例如：

```text
明天6点提醒我起床
6月5日下午3点提前10分钟提醒我开会
```

系统会把自然语言解析为日历事件，并在提醒时间触发提醒逻辑。

## 技术选型

| 模块 | 技术 | 说明 |
| --- | --- | --- |
| 后端框架 | Spring Boot 3.2.x | REST API、依赖注入、配置管理 |
| Java 版本 | Java 17 | Spring Boot 3 的稳定运行版本 |
| 构建工具 | Maven | 项目构建、测试、依赖管理 |
| HTTP 接口 | Spring Web | 提供文字交互、语音上传、日历查询接口 |
| 数据访问 | Spring Data JPA | 管理日历事件持久化 |
| 开发数据库 | H2 | 默认内存数据库，便于本地启动和测试 |
| 参数校验 | Spring Validation | 校验请求参数 |
| 提醒调度 | Spring TaskScheduler | 在提醒时间触发任务 |
| Agent 解析 | CalendarIntentParser 接口 | 当前提供规则解析器，后续可替换为 LLM Agent |
| 语音识别 | SpeechToTextService 接口 | 当前是 stub，后续可接 Whisper、讯飞、阿里云等 ASR |

## 项目结构

```text
src/main/java/com/example/voicecalendar
├── agent       # Agent 编排、自然语言解析、意图模型
├── calendar    # 日历事件实体、仓库、业务服务
├── reminder    # 提醒调度和触发逻辑
├── speech      # 语音转文字接口和默认占位实现
├── web         # REST Controller 和 DTO
├── config      # 应用配置、调度线程池
└── common      # 统一错误响应
```

## 当前接口

### 文字交互

```bash
curl -X POST http://localhost:8080/api/agent/text \
  -H "Content-Type: application/json" \
  -d '{"userId":"u1","content":"明天6点提醒我起床"}'
```

### 语音交互

```bash
curl -X POST http://localhost:8080/api/agent/voice \
  -F "userId=u1" \
  -F "file=@/path/to/audio.wav"
```

当前语音接口会返回 `501`，因为默认的 `SpeechToTextService` 只是占位实现。接入真实 ASR 后，这个接口会复用同一套 Agent 和日历创建流程。

### 查询日历事件

```bash
curl "http://localhost:8080/api/events?userId=u1"
```

### 取消日历事件

```bash
curl -X DELETE http://localhost:8080/api/events/{eventId}
```

## 核心流程

```text
文字输入 / 语音上传
        ↓
语音转文字 SpeechToTextService
        ↓
Agent 编排 CalendarAgentService
        ↓
自然语言解析 CalendarIntentParser
        ↓
创建 CalendarEvent
        ↓
ReminderSchedulerService 注册提醒任务
        ↓
提醒时间到达后触发提醒逻辑
```

## 后续扩展建议

1. 接入真实 ASR：实现 `SpeechToTextService`，把音频文件转成文本。
2. 接入真实 LLM Agent：实现或替换 `CalendarIntentParser`，让大模型输出结构化 JSON 意图。
3. 替换生产数据库：把 H2 换成 MySQL 或 PostgreSQL。
4. 增加提醒通道：在 `ReminderSchedulerService.triggerReminder` 中接入 WebSocket、短信、邮件或 App Push。
5. 增加用户系统：把当前的 `userId` 字符串升级为账号、权限和多端同步。

## 运行

```bash
mvn spring-boot:run
```

## 测试

```bash
mvn test
```
