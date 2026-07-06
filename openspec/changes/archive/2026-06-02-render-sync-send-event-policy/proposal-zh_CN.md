## 背景

Android 已提供由 delegator 驱动的 `syncSendEvent(event)` 策略，宿主代码可决定哪些页面事件必须同步传递到 Kotlin。iOS 此前缺少相同的策略钩子，HarmonyOS 最初依赖渲染侧默认值，也没有宿主/delegator 覆盖点，导致各平台对 `onBackPressed` 及未来可能需要同步派发的页面事件处理不一致。

完成首轮平台对齐后，HarmonyOS 的实践还表明：旋转或调整尺寸时，`rootViewSizeDidChanged` 需要由业务控制的同步路径，以防止出现一帧白屏。若异步传递该事件，Kotlin 在当前帧中可能仍使用旧的根视图尺寸布局子节点。因此本变更需要同时描述两层内容：跨平台同步策略对齐，以及建立在该策略上的 HarmonyOS 白屏缓解措施。

## 变更内容

- 为 iOS 新增由 delegator 驱动的 `syncSendEvent(event)` 策略，默认同步处理 `onBackPressed`。
- 在 iOS render view/core 中新增显式 `sendWithEvent(..., sync)` 通路，使渲染层只执行同步策略而不自行决策。
- 在 HarmonyOS ArkTS 中新增面向宿主/delegator 的 `syncSendEvent(event)` 策略，并通过 ArkTS、NAPI、render view 和 render core 建立显式 `sendEventSync` 通路。
- 除非宿主覆盖策略，否则三个平台均默认仅同步 `onBackPressed`。
- 未提供覆盖策略时，普通页面事件维持现有异步行为。
- HarmonyOS 将 `rootViewSizeDidChanged` 的默认策略从 SDK 硬编码同步改回宿主控制。
- HarmonyOS 将白屏缓解触发点移至 `onSizeChange`，使业务可在布局计算前选择提前同步渲染。
- 业务未选择同步处理 `rootViewSizeDidChanged` 时，HarmonyOS 继续使用 `onAreaChange` 作为回退路径。
- 提供宿主/delegator 覆盖示例，业务可通过覆盖 `syncSendEvent(event)` 为 `rootViewSizeDidChanged` 启用白屏缓解。

## 能力

### 新增能力

- `render-sync-send-event-policy`：在 iOS 和 HarmonyOS 上提供由宿主/delegator 控制的页面事件同步派发，与 Android 语义对齐。

### 修改的能力

- `render-sync-send-event-policy`：HarmonyOS 的 `rootViewSizeDidChanged` 采用同样的宿主控制策略，并允许业务选择提前同步渲染，避免旋转/调整尺寸期间出现白屏。

## 影响

- 受影响模块：
  - `core-render-ios/`：delegator、render view、render core。
  - `core-render-ohos/`：ArkTS controller、NAPI bridge、render view、render core、类型声明、调度器和日志清理。
  - `ohosApp/`：delegator 覆盖示例。
- 受影响 API：
  - iOS 新增 delegator `syncSendEvent:` 和显式 `sendWithEvent:data:sync:` 通路。
  - HarmonyOS 新增 ArkTS `sendEventSync(...)` 及宿主 `syncSendEvent(event)` 覆盖点。
  - HarmonyOS 业务代码可为 `rootViewSizeDidChanged` 覆盖 `syncSendEvent(event)`，启用防白屏路径。
- 受影响平台：iOS 和 HarmonyOS 进行对齐；HarmonyOS 还把 `rootViewSizeDidChanged` 默认策略改为宿主控制；Android 作为语义基线。
- 破坏性行为说明：HarmonyOS SDK 不再默认同步 `rootViewSizeDidChanged`，业务必须显式覆盖 `syncSendEvent(event)` 才能启用该优化。

## 非目标

- 不修改 Android 行为。
- 不默认同步所有页面事件。
- 不把事件策略决策移入 render core。
- 除对齐派发时序外，不重新设计返回键模块语义。
- 宿主/delegator 可控制策略后，不强制 HarmonyOS SDK 默认同步 `rootViewSizeDidChanged`。
- 不移除 HarmonyOS 的 `onAreaChange` 回退路径。
