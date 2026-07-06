## 背景

Android 已实现目标形态：

- `KuiklyRenderViewBaseDelegator.syncSendEvent(event: String): Boolean` 是宿主覆盖点。
- 渲染代码在决定是否同步派发事件前查询该策略。
- 普通页面事件默认异步，`onBackPressed` 默认同步。

变更前的平台差异：

- iOS 主要根据线程上下文派发页面事件，缺少 delegator 级 `syncSendEvent(event)` 策略钩子。
- iOS 的 `onBackPressedWithCompletion:` 仍进入常规事件发送路径，但这类事件没有显式的宿主同步策略。
- HarmonyOS 最初在渲染侧提供 `syncSendEvent(event_name)` 并默认同步 `onBackPressed`，但宿主侧不能像 Android 一样方便地覆盖同步策略。

首轮对齐后，HarmonyOS 还暴露出旋转和调整尺寸时的白屏问题：

- 若 `rootViewSizeDidChanged` 使用普通异步路径，事件可能到达过晚。
- 若布局已经使用旧根尺寸，事件才被传递，子视图会有一帧仍使用旧布局，从而出现白色闪烁。
- 因此 HarmonyOS 既需要跨平台一致的宿主同步策略，也需要更早的平台触发点，以支持可选的白屏缓解路径。

组合后的变更包括：

- 跨平台策略对齐：宿主/delegator 决策，渲染层执行。
- HarmonyOS 防白屏扩展：业务可选择在布局计算前同步处理 `rootViewSizeDidChanged`。

### 各平台白屏缓解模型

| 平台 | 触发点 | 为何能影响同一帧 | 同步机制 |
| --- | --- | --- | --- |
| Android | measure/layout 期间的 `onSizeChanged` | `remeasureIfNeeded()` 在同一次过程中强制重新测量子节点 | `ConditionVariable` 阻塞主线程，直到 context 线程完成 |
| iOS | 暂存 frame 更新时的 `setFrame:` | CATransaction 在同一 run loop 中统一提交 frame 变更 | `dispatch_sync(contextQueue)` 阻塞主线程 |
| HarmonyOS | 布局计算完成前的 `onSizeChange` | C-API 标记节点属性为脏，后续布局阶段使用新值 | `DirectRunOnCurThread` 在主线程同步执行 |

## 目标与非目标

**目标：**

- 使 iOS、HarmonyOS 与 Android 策略形态一致：宿主/delegator 决策，渲染层执行。
- 默认同步 `onBackPressed`。
- 默认异步处理非返回键页面事件。
- 允许宿主按事件覆盖同步策略，无需修改 render core。
- 保持现有事件派发调用方兼容。
- HarmonyOS 的 `rootViewSizeDidChanged` 改为宿主/delegator 层选择启用，而非 SDK 默认硬编码。
- HarmonyOS 在当前布局使用旧尺寸前，通过 `onSizeChange` 触发可选的白屏缓解路径。
- 未启用同步尺寸处理时，保留 `onAreaChange` 回退路径。
- 清理调查期间添加的临时诊断日志。

**非目标：**

- 不重构 Android。
- 不把所有生命周期事件改为同步传递。
- 不修改无关的原生回调同步语义。
- 宿主策略存在后，不强制 HarmonyOS 默认同步 `rootViewSizeDidChanged`。
- 不移除 HarmonyOS 的 `onAreaChange` 回退路径。
- 不重新设计 DSL 模式边界；Self-DSL 和 Compose DSL 使用相同渲染器行为。

## 设计决策

### 决策 1：策略位于宿主/delegator 层

同步/异步决策属于面向宿主的 delegator/controller，而非 render core。

理由：

- 与 Android 语义一致。
- render core 不包含策略，更容易理解。
- 业务无需派生渲染内部实现即可覆盖行为。

### 决策 2：render/core 只负责执行

宿主完成决策后，iOS 和 HarmonyOS 渲染层接收显式 `sync` 布尔值。

理由：

- 防止渲染代码硬编码业务决策。
- 使执行路径明确且可测试。
- 为现有调用方保留默认路径辅助函数。

### 决策 3：默认仅同步 `onBackPressed`

宿主未覆盖策略时，仅 `onBackPressed` 同步。

理由：

- 与 Android 基线一致。
- 降低普通事件的回归风险。
- 保持生命周期类事件的现有异步吞吐。

### 决策 4：保留兼容包装入口

现有 `sendEvent` / `sendWithEvent:data:` 入口继续可用，并委托到新的显式同步路径。

理由：

- 避免大范围修改调用方。
- 支持渐进采用。

### 决策 5：HarmonyOS 的 `rootViewSizeDidChanged` 由宿主控制

若需同步处理 `rootViewSizeDidChanged`，HarmonyOS 宿主代码必须显式启用。

理由：

- 与 Android、iOS 的宿主/delegator 策略形态一致。
- 避免把防白屏路径无条件施加给所有现有业务页面。
- 不了解或不需要该优化的业务仍使用原异步路径。

### 决策 6：在 `onSizeChange` 触发 HarmonyOS 防白屏路径

业务对 `syncSendEvent(rootViewSizeDidChanged)` 返回 `true` 时，HarmonyOS 在 `onSizeChange` 提前处理尺寸变化，不等待 `onAreaChange`。

理由：

- `onAreaChange` 可能在当前帧已使用旧根尺寸布局子节点后才触发。
- `onSizeChange` 足够早，同步 Kotlin 布局和 C-API 脏标记可以影响当前帧。
- 一个策略钩子同时控制事件是否同步以及 HarmonyOS 是否走提前触发路径。

### 决策 7：HarmonyOS 保留完整的 `onAreaChange` 回退路径

`onAreaChange` 继续检测并处理尚未处理的尺寸变化。

理由：

- 业务保持原异步路径时仍能保证正确性。
- 防范 `onSizeChange` 未执行或未完全覆盖转换的边缘情况。
- 避免新增第二个业务配置开关。

### 决策 8：保留 C++ HarmonyOS 回退同步策略

即使 ArkTS 已负责面向业务的决策，`KRRenderView::syncSendEvent` 仍可保留 `rootViewSizeDidChanged` 回退同步规则。

理由：

- 面向业务的策略在 ArkTS 中决策，并通过显式同步通路转发。
- 渲染侧回退不会干扰显式 ArkTS 路径。
- 原生代码不经显式 ArkTS 覆盖路径进入渲染辅助函数时，它仍能提供保护。

## 目标状态

### iOS

- `KuiklyRenderViewControllerBaseDelegator` 暴露 `-syncSendEvent:`。
- Delegator 的 `sendWithEvent:data:` 根据宿主策略计算 `sync`，再转发到 `sendWithEvent:data:sync:`。
- `KuiklyRenderView` 和 `KuiklyRenderCore` 接受显式 `sync`。
- `KuiklyRenderCore` 使用显式同步标志驱动同步 context 执行，并在需要时刷新 UI。
- `onBackPressedWithCompletion:` 使用相同的策略控制事件路径。

### HarmonyOS

- ArkTS controller 暴露 `syncSendEvent(event: string): boolean` 供宿主覆盖。
- ArkTS controller 提供 `sendEventSync(...)` / 显式同步派发通路。
- NAPI 暴露 `sendEventSync`。
- `KRRenderView` 和 `KRRenderCore` 接受显式同步覆盖，同时保留兼容辅助入口。
- 默认宿主策略仅对 `onBackPressed` 返回 `true`。
- 业务为 `rootViewSizeDidChanged` 返回 `true` 时，`onSizeChange` 提前同步处理尺寸变化，避免白屏。
- 业务不启用时，`onAreaChange` 保留原异步尺寸变化路径。
- 示例/业务 ArkTS 代码可覆盖 `syncSendEvent(event)`，演示如何启用白屏缓解。

## 验证计划

- 验证 iOS 和 HarmonyOS 默认仍同步派发 `onBackPressed`。
- 验证普通事件默认仍异步。
- 验证宿主覆盖点可强制同步其他事件，且无需修改 render core。
- 验证未显式使用同步 API 的现有调用方仍可编译，并经过兼容包装入口。
- 验证宿主未覆盖策略时，HarmonyOS 的 `rootViewSizeDidChanged` 默认仍异步。
- 验证只有业务通过 `syncSendEvent(rootViewSizeDidChanged)` 启用时，HarmonyOS 白屏缓解才生效。
- 验证禁用提前同步路径时，HarmonyOS 的 `onAreaChange` 仍正确处理尺寸变化。
- 验证临时 `[SyncDiag]` 调查日志已删除。

## 文件变更

### iOS

- `core-render-ios/Extension/KuiklyRenderViewControllerBaseDelegator.h`
- `core-render-ios/Extension/KuiklyRenderViewControllerBaseDelegator.m`
- `core-render-ios/View/KuiklyRenderView.h`
- `core-render-ios/View/KuiklyRenderView.m`
- `core-render-ios/Core/KuiklyRenderCore.h`
- `core-render-ios/Core/KuiklyRenderCore.m`

### HarmonyOS

- `core-render-ohos/src/main/ets/IKuiklyRenderView.ets`
- `core-render-ohos/src/main/ets/KRNativeRenderController.ets`
- `core-render-ohos/src/main/cpp/types/index.d.ts`
- `core-render-ohos/src/main/cpp/napi_init.cpp`
- `core-render-ohos/src/main/cpp/libohos_render/view/IKRRenderView.h`
- `core-render-ohos/src/main/cpp/libohos_render/view/KRRenderView.h`
- `core-render-ohos/src/main/cpp/libohos_render/view/KRRenderView.cpp`
- `core-render-ohos/src/main/cpp/libohos_render/core/KRRenderCore.h`
- `core-render-ohos/src/main/cpp/libohos_render/core/KRRenderCore.cpp`
- `core-render-ohos/src/main/cpp/libohos_render/scheduler/KRContextScheduler.cpp`
- `core-render-ohos/src/main/cpp/libohos_render/scheduler/KRUIScheduler.cpp`
- `core-render-ohos/src/main/cpp/libohos_render/foundation/thread/KRThread.h`

### 示例/宿主示例

- `ohosApp/entry/src/main/ets/kuikly/KuiklyViewDelegate.ets`
