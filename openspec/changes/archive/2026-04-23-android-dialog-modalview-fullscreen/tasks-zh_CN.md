## 1. 主题配置

- [x] 1.1 在 `androidApp/src/main/res/values/styles.xml` 中新增 `MyDialogFullScreen` 主题。
  - 设置 `windowIsFloating=false`。
  - 将 `windowBackground` 设为透明。
  - 禁用 `backgroundDimEnabled`。

## 2. ModalView 实现

- [x] 2.1 创建继承自 `KRView` 的 `MyModalView` 类。
  - 新增 `didMoveToWindow` 标志，防止重复创建 Dialog。
  - 实现 `onAddToParent`：从父节点移除自身并调用 `setupDialog()`。
  - 实现 `onDestroy`：关闭 Dialog 并清除引用。
- [x] 2.2 实现 `setupDialog()` 方法。
  - 通过 `findActivity()` 从 Context 获取 Activity。
  - 使用 `R.style.MyDialogFullScreen` 创建 Dialog。
  - 从原父节点移除后调用 `setContentView(this)`。
  - 设置 `setCancelable(false)` 和 `setCanceledOnTouchOutside(false)`。
- [x] 2.3 配置 Dialog Window 以全屏显示。
  - 清除 `FLAG_LAYOUT_INSET_DECOR` 和 `FLAG_DIM_BEHIND`。
  - 添加 `FLAG_LAYOUT_IN_SCREEN`、`FLAG_LAYOUT_NO_LIMITS` 和 `FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS`。
  - 设置沉浸式 `systemUiVisibility`（稳定布局、隐藏导航栏和全屏）。
  - 设置 `statusBarColor=0` 和 `navigationBarColor=0`。
  - 清除 `DecorView` 的内边距和背景。
- [x] 2.4 新增 API 28 及以上的刘海/裁切区域支持。
  - 设置 `layoutInDisplayCutoutMode = LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS`。
  - 设置宽高为 `MATCH_PARENT`、`gravity = FILL`、边距为 0。

## 3. 测试

- [x] 3.1 在无刘海的标准 Android 设备上验证全屏覆盖。
  - 运行 `dumpsys window windows`，确认 `Requested w/h` 等于显示区域尺寸。
- [x] 3.2 在华为等刘海设备上验证全屏覆盖。
  - 确认 Dialog 延伸到裁切区域且高度未被截断。
- [x] 3.3 验证无障碍隔离。
  - 启用 TalkBack，确认滑动导航被限制在模态内容内。
  - 确认底层 Activity 元素无法获得焦点。
- [x] 3.4 验证生命周期。
  - 确认 ModalView 销毁时 Dialog 会关闭。
  - 确认反复显示和隐藏后没有内存泄漏。

## 4. 文档

- [x] 4.1 按 Angular 约定更新提交信息。
- [x] 4.2 完成 OpenSpec 产物（proposal、design、spec 和 tasks）。
