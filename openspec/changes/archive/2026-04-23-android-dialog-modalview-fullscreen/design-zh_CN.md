## 背景

Android 上当前的 ModalView 示例使用 `addContentView` 将内容覆盖在 Activity 上方。该方案在视觉上可用，但无法阻止底层元素获得无障碍焦点：TalkBack 等屏幕阅读器仍能导航和读出模态框下方的内容。

基于 `Dialog` 的 ModalView 会创建独立 `Window` 和独立的无障碍节点树，从而自然隔离模态内容与底层 Activity。但 Android `Dialog` 的以下默认行为与全屏覆盖需求冲突：

1. 多数主题默认设置 `windowIsFloating=true`，会增加内边距和最小宽度约束。
2. `FLAG_LAYOUT_INSET_DECOR` 会使 Window 避开状态栏、导航栏等系统栏。
3. API 28 及以上默认排除刘海等显示裁切区域。
4. `show()` 会重置以代码设置的 `DecorView` 内边距。

本变更仅适用于 Android 的示例模块 `androidApp/`。

## 目标与非目标

**目标：**

- 创建基于 Dialog 的 ModalView，实现真正全屏渲染，覆盖状态栏、刘海和导航栏。
- 确保无障碍焦点被正确限制在模态框内。
- 支持华为等刘海设备且不截断高度。
- 在视图销毁时自动清理 Dialog 生命周期。

**非目标：**

- 修改 iOS、HarmonyOS、Web 或小程序渲染器。
- 修改 `core/` 或 `compose/` 模块。
- 提供生产可用的框架级 ModalView API；本变更仅用于示例。
- 为模态框的显示与隐藏增加动画或过渡效果。

## 设计决策

### 使用 Dialog，而不是 PopupWindow 或自定义 Window

**理由**：Dialog 原生提供独立无障碍节点树、生命周期管理，以及点击外部区域和取消事件处理。PopupWindow 与 Activity 共用同一个 Window，无法隔离无障碍节点；自定义 Window 则需要手动管理 token。

**备选方案**：通过 `WindowManager.addView()` 使用 `TYPE_APPLICATION_PANEL`。该方案需要 `SYSTEM_ALERT_WINDOW` 权限才能可靠地全屏显示，也不能提供无障碍隔离，因此不采用。

### 使用 `windowIsFloating=false` 的自定义主题

**理由**：默认的 `Theme_Translucent_NoTitleBar` 设置了 `windowIsFloating=true`，会强制最小宽度并增加默认边距。自定义主题可显式禁用浮动行为。

**备选方案**：创建后通过代码覆盖主题属性。由于 `windowIsFloating` 必须在 `Dialog` 初始化内部 Window 状态之前设置，因此不采用。

### 在 API 28 及以上设置 `layoutInDisplayCutoutMode=ALWAYS`

**理由**：不设置时，Dialog Window 会被限制在排除刘海的“安全区域”内。在刘海高度为 120px 的华为设备上，Dialog 高度会从 2412px 截断为 2292px。只有该标志能让内容延伸到显示裁切区域。

**备选方案**：`LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES` 只允许内容从短边延伸；要在任意屏幕方向实现完全覆盖，必须使用 `ALWAYS`。

### 在 `setContentView` 前从父节点移除视图

**理由**：View 只能有一个父节点。渲染器会先把该视图添加到 Activity 的视图树，因此在将其设置为 Dialog 内容前必须从原父节点移除。

## 风险与权衡

- **风险**：Dialog 创建独立 Window，内存开销可能略高于 `addContentView`。**缓解措施**：在 `onDestroy` 时关闭 Dialog 并管理其生命周期。
- **风险**：API 30 及以上已弃用 `systemUiVisibility` 标志，推荐改用 `WindowInsetsController`。**缓解措施**：当前为兼容较宽 API 范围继续使用旧标志，提升 `minSdk` 后可迁移。
- **风险**：小米、OPPO 等厂商可能定制 WindowManager 并忽略部分标志。**缓解措施**：`layoutInDisplayCutoutMode` 属于 AOSP API，通常会得到遵守，且方案已在华为设备验证。

## 迁移计划

不适用。本变更是新的示例实现，无需迁移。

## 待确认问题

- 是否应将此模式提升为 `core-render-android` 中的框架级组件？
- iOS 渲染器应如何实现等效的无障碍隔离，是否使用 `UIAccessibilityScreenChangedNotification`？
