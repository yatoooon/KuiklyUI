# mobile-test-mvp

KuiklyUI AI 移动端自动化测试 MVP：Appium 后端、view-tree、MobileDriver/HTTP API、跨端 E2E。

## 新增需求

### 需求：MobileDriver SHALL 为 AI 客户端抽象 Appium

移动测试工具 MUST 暴露 `MobileDriver` 接口（启动/停止会话、getSnapshot/getViewTree、tap、input、scroll、back、waitFor、assert*、screenshot），且 MUST NOT 要求 AI 客户端直接调用 Appium WebDriver API。

#### 场景：场景脚本只使用驱动接口

- **GIVEN** 测试场景位于测试框架的 `scenarios/` 下
- **WHEN** 场景在已启动的模拟器上运行
- **THEN** 场景使用实现 `MobileDriver` 的 `AppiumMobileDriver`
- **AND** 除驱动实现外，不导入 `webdriverio` 会话方法

### 需求：HTTP 服务 SHALL 暴露便于 curl 调用的测试 API

工具 MUST 提供 HTTP 服务，端点包括 `/status`、`/start-session`、`/view-tree`、`/tap`、`/input`、`/scroll`、`/back`、`/assert-visible`、`/assert-text`、`/restart-app` 和 `/stop-session`。

#### 场景：AI curl 工作流

- **GIVEN** Appium 和 HTTP 服务正在运行
- **WHEN** 客户端向 `/start-session` POST 必需的平台字段
- **AND** GET `/view-tree?visible=true`
- **AND** 使用选择器 POST `/tap`
- **THEN** 每个响应均为 JSON `{ok: true, ...}` 或 `{ok: false, error: "..."}`

### 需求：view-tree SHALL 暴露用于自动化的 Kuikly 语义信息

标准化视图树文本 MUST 包含 Kuikly 视图类名（启用 debugUIInspector 时）、testTag、文本、边界，以及可用的平台原始类型。

#### 场景：启用 debugUIInspector 的 Compose 示例

- **GIVEN** 调试示例页面设置 `debugUIInspector() = true` 和 `Modifier.testTag`
- **WHEN** 客户端获取视图树
- **THEN** 节点显示可用作选择器的类名和 testTag 值

### 需求：证据文件 SHALL 写入检出目录下的 logs

运行时快照、截图和场景报告 MUST 写入 `<checkout-root>/logs/`；检出根目录是包含 `settings.gradle.kts` 的主克隆或 Git worktree。

#### 场景：在 worktree 中执行

- **GIVEN** 工具从 Git worktree 检出目录运行
- **WHEN** E2E 完成
- **THEN** 报告出现在该 worktree 的 `logs/` 目录

### 需求：工具分发 SHALL 位于 kuikly-harness 而非 SDK

移动测试实现 MUST 位于 kuikly-harness 的 `.agents/skills/kuikly-mobile-test/`，MUST NOT 包含在 KuiklyUI SDK 发布产物中。

#### 场景：SDK 仓库布局

- **GIVEN** KuiklyUI SDK 仓库
- **WHEN** 检查已发布的 SDK 模块
- **THEN** SDK 目录树中不存在 `tools/mobile-test/` 包

### 需求：SDK SHALL 将 testTag 暴露到原生无障碍树

iOS 和 Android 上的 Kuikly 渲染层 MUST 将 `testTag` 映射为平台无障碍标识符；配合适当的无障碍元素暴露规则，Appium 应可定位元素。

#### 场景：iOS 叶子节点 testTag

- **GIVEN** 叶子原生视图设置了 `css_testTag`（例如 nav_back Image）
- **WHEN** 抓取 XCUITest 页面源
- **THEN** 节点作为无障碍元素出现，标识符或名称中包含 testTag
