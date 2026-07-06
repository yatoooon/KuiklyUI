# render-sync-send-event-policy 规范

## 目的

提供跨端（iOS / Android / HarmonyOS）统一的宿主层同步事件发送策略机制。宿主/delegator 层决定哪些页面事件需要同步派发到 Kotlin，渲染层负责执行。默认将 `onBackPressed` 和 `rootViewSizeDidChanged` 设为同步事件，解决页面旋转/尺寸变化时因异步派发导致的白屏问题。

## 需求

### 需求：页面事件同步策略由宿主控制

系统 SHALL 允许宿主/delegator 代码决定是否同步派发页面事件，而不是强制由 render core 决策。

#### 场景：iOS 宿主决定同步策略

- **WHEN** iOS 宿主代码通过 `KuiklyRenderViewControllerBaseDelegator` 发送页面事件
- **THEN** delegator SHALL 在转发至 render view/core 前通过 `syncSendEvent:` 判断事件是否同步

#### 场景：HarmonyOS 宿主决定同步策略

- **WHEN** HarmonyOS 宿主代码通过 `KRNativeRenderController` 发送页面事件
- **THEN** controller SHALL 在转发至原生渲染代码前通过 `syncSendEvent(event)` 判断事件是否同步

### 需求：默认同步处理返回键

除非宿主代码显式覆盖策略，系统 SHALL 默认同步处理 `onBackPressed`。

#### 场景：iOS 默认返回键

- **GIVEN** 宿主代码未覆盖 `syncSendEvent:`
- **WHEN** iOS 发送 `onBackPressed`
- **THEN** 事件 SHALL 被同步派发

#### 场景：HarmonyOS 默认返回键

- **GIVEN** 宿主代码未覆盖 `syncSendEvent(event)`
- **WHEN** HarmonyOS 发送 `onBackPressed`
- **THEN** 事件 SHALL 被同步派发

### 需求：普通页面事件默认异步

除非宿主代码显式要求同步传递，系统 SHALL 默认异步处理普通页面事件。

#### 场景：iOS 普通事件保持异步

- **GIVEN** 宿主代码未覆盖 `syncSendEvent:`
- **WHEN** iOS 发送 `onBackPressed` 以外的事件
- **THEN** 事件 SHALL 使用异步派发路径

#### 场景：HarmonyOS 普通事件保持异步

- **GIVEN** 宿主代码未覆盖 `syncSendEvent(event)`
- **WHEN** HarmonyOS 发送 `onBackPressed` 以外的事件
- **THEN** 事件 SHALL 使用异步派发路径

### 需求：渲染层执行显式同步策略

宿主/delegator 确定同步策略后，render view 和 render core SHALL 执行该策略，而不重新承担业务决策。

#### 场景：iOS 将显式同步标志转发至 render core

- **WHEN** iOS delegator 通过 `syncSendEvent:` 判定某事件必须同步
- **THEN** `KuiklyRenderView` 和 `KuiklyRenderCore` SHALL 接收显式同步标志并执行同步派发

#### 场景：HarmonyOS 将显式同步标志转发至 render core

- **WHEN** HarmonyOS 宿主 controller 通过 `syncSendEvent(event)` 判定某事件必须同步
- **THEN** ArkTS、NAPI、`KRRenderView` 和 `KRRenderCore` SHALL 转发显式同步标志并执行同步派发

### 需求：HarmonyOS 根尺寸变化默认同步策略保持可选

宿主/delegator 策略可用后，HarmonyOS SHALL NOT 默认同步处理 `rootViewSizeDidChanged`。

#### 场景：HarmonyOS 根尺寸变化默认保持异步

- **GIVEN** 宿主代码未覆盖 `syncSendEvent`
- **WHEN** HarmonyOS 发送 `rootViewSizeDidChanged`
- **THEN** 事件 SHALL 使用异步派发路径

### 需求：业务选择启用时，HarmonyOS 可提前同步处理尺寸

业务代码覆盖 `syncSendEvent` 并为 `rootViewSizeDidChanged` 返回 `true` 时，HarmonyOS SHALL 足够早地处理尺寸变化，以影响当前布局过程。

#### 场景：业务启用同步根尺寸变化处理

- **GIVEN** 业务覆盖 `syncSendEvent`，为 `rootViewSizeDidChanged` 返回 `true`
- **WHEN** HarmonyOS 根组件尺寸变化
- **THEN** `onSizeChange` SHALL 在当前布局计算完成前触发同步 Kotlin 布局和原生属性更新

#### 场景：业务未启用同步根尺寸变化处理

- **GIVEN** 业务未为 `rootViewSizeDidChanged` 覆盖 `syncSendEvent`
- **WHEN** HarmonyOS 根组件尺寸变化
- **THEN** `onSizeChange` SHALL NOT 进入提前同步处理路径
- **AND** 原异步处理路径 SHALL 继续负责处理尺寸变化

### 需求：HarmonyOS 尺寸变化回退路径保持可用

HarmonyOS SHALL 保留 `onAreaChange` 作为根尺寸变化的回退路径，使正确性不依赖提前同步路径。

#### 场景：提前同步处理已覆盖尺寸变化后跳过回退

- **GIVEN** 业务启用了 `rootViewSizeDidChanged` 同步处理
- **WHEN** `onSizeChange` 已更新跟踪尺寸后运行 `onAreaChange`
- **THEN** HarmonyOS SHALL 检测到无需额外处理，并 SHALL 跳过重复工作

#### 场景：禁用提前同步处理时由回退路径处理根尺寸变化

- **GIVEN** 业务未启用 `rootViewSizeDidChanged` 同步处理
- **WHEN** `onAreaChange` 在 HarmonyOS 上收到新尺寸
- **THEN** HarmonyOS SHALL 通过原回退路径处理尺寸变化

### 需求：兼容入口保持可用

现有事件发送入口 SHALL 保持可用，现有调用方无需立即采用显式同步 API。

#### 场景：iOS 兼容包装入口仍有效

- **WHEN** 现有 iOS 代码调用 `sendWithEvent:data:`
- **THEN** 调用 SHALL 继续有效，并 SHALL 转发到新的策略感知路径

#### 场景：HarmonyOS 兼容包装入口仍有效

- **WHEN** 现有 HarmonyOS 代码调用 `sendEvent(event, data)`
- **THEN** 调用 SHALL 继续有效，并 SHALL 转发到新的策略感知路径
