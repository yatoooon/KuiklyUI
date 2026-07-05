# KuiklyUI Agent Guide

本文件是 AI 编码工具在 KuiklyUI 仓库中的统一工作约定。开始修改前先阅读本文件；涉及具体领域时，按下方路由加载 `.agents/skills/` 中对应的 `SKILL.md`。

## 项目定位

KuiklyUI 是基于 Kotlin Multiplatform 的跨平台 UI 框架，主要支持 Android、iOS、HarmonyOS、Web 和小程序。

- `core/`：响应式 UI、布局、Bridge、基础组件与模块。
- `compose/`：Kuikly Compose DSL，包名主要为 `com.tencent.kuikly.compose`。
- `core-render-android/`、`core-render-ios/`、`core-render-ohos/`、`core-render-web/`：平台渲染实现。
- `core-annotations/`、`core-ksp/`：注解与代码生成。
- `demo/` 及各平台 App：示例、集成和验证入口。
- `docs/`：公开文档；行为或 API 改变时同步更新。
- `openspec/`：较大需求的 proposal、design、tasks 与最终 spec。

## 工作原则

1. 先定位调用链、现有测试和平台实现，再修改代码。
2. 优先修复根因，避免只为单个平台或单个测试增加特判。
3. 保持修改范围最小，不顺带重构无关代码，不覆盖用户已有改动。
4. `commonMain` 不直接引用平台 API；优先使用 Kuikly 或 Module 能力，谨慎新增 `expect/actual`。
5. 修改跨平台协议、View、Module 或序列化格式时，检查所有已支持平台的实现与注册。
6. 不手工修改生成目录、构建产物、Pods、`node_modules` 或 KSP 生成代码。
7. 新增或改变公开 API 时补充测试和文档，并考虑二进制/源码兼容性。
8. 没有实际运行的检查不得声称通过；无法执行时明确说明原因。

## DSL 规则

### Kuikly DSL

- UI 属性放在 `attr {}`，事件放在 `event {}`，引用放在 `ref {}`。
- 优先使用 Flexbox 和动态页面尺寸；根容器避免硬编码屏幕宽高。
- 滚动容器必须有明确尺寸约束。
- `Text`、`Input` 等叶子节点不要使用 `padding`，改用外层容器或 `margin`。
- `attr {}` 内避免耗时或有副作用的逻辑；响应式字段使用尽可能小的更新粒度。
- 所有 Kuikly UI、响应式状态和 Module 访问遵守 Kuikly 线程约束。

### Kuikly Compose DSL

- 只有 Compose Runtime 使用 `androidx.compose.runtime.*`。
- UI、Foundation、Material、Animation 等使用 `com.tencent.kuikly.compose.*`，不要误用对应的 AndroidX UI 包。
- Kuikly Compose 与 Jetpack Compose API 并非完全一致；使用组件或 Modifier 前先搜索仓库中的真实定义和现有用例。
- 页面使用 `ComposeContainer`、`setContent` 和 `@Page`；`willInit()` 阶段不要访问尚未注册的 Module。

## OpenSpec 使用边界

以下改动先检查 `openspec/`，通常需要 proposal/design/tasks：

- 新功能或明显改变用户行为；
- 跨模块、跨平台协议或架构调整；
- 公开 API 的新增、删除或语义变化；
- 需要分阶段交付的性能或稳定性工程。

局部 bug 修复、测试补充、文档修正和不改变行为的小型重构不强制新建 OpenSpec。若已有相关 spec，修改必须保持一致。

## 项目 Skills

按任务需要读取对应 Skill；不要一次性加载全部参考资料：

- UI、布局、组件、路由和基础 Module：`kuikly-ui-framework`
- 动画：`kuikly-animation`
- 响应式状态与指令：`kuikly-reactive-observer`
- 网络和 JSON：`kuikly-network-and-json`
- 协程、异步和线程安全：`kuikly-coroutines-threading`
- 自定义原生 View：`kuikly-expand-view`
- 自定义原生 API/Module：`kuikly-expand-api`
- Assets 与跨端资源：`kuikly-assets-resource`
- 可见性与曝光：`kuikly-visibility-exposure`
- 多模块配置：`kuikly-multi-module-config`
- Compose 与 Kuikly DSL 混用：`kuikly-compose-interop-dsl`
- Compose 重组报告分析：`kuikly-recomposition-analyzer`

Skill 根目录：`.agents/skills/`。

## 验证

根据改动选择最小但充分的验证集，并先用 `./gradlew tasks` 或模块现有配置确认任务存在：

- Kotlin/common 或模块逻辑：运行受影响模块的编译任务和单元测试。
- Android：运行受影响模块的 Android 编译/测试；必要时构建 `:androidApp:assembleDebug`。
- Compose：至少编译受影响的 Compose target，并运行相关测试。
- iOS、OHOS、Web：涉及对应实现时执行目标平台编译；环境缺失则说明未覆盖的平台。
- 文档或配置：检查链接、示例命令和版本号与仓库实际配置一致。

全量 `./gradlew build` 成本高，不应作为每次局部改动的默认检查；发布、构建系统或广泛跨模块变更除外。

## 提交约定

提交信息遵循 Conventional Commits，例如 `feat: ...`、`fix: ...`、`docs: ...`、`refactor: ...`、`test: ...`、`chore: ...`。除非用户明确要求，不主动提交、推送或创建 PR。

## 第三方来源

`.agents/skills/` 基于 Tencent-TDS/KuiklyUI-AI。使用与再分发受 `.agents/THIRD_PARTY_LICENSES/KuiklyUI-AI-LICENSE.txt` 约束。
