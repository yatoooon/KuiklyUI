## 背景

当前基于 `addContentView` 的 ModalView 实现无法正确阻止底层内容获得无障碍焦点，导致屏幕阅读器读出模态框下方的元素。需要改用基于 `Dialog` 的方案，通过独立 Window 实现正确的无障碍隔离；同时，Dialog 必须真正全屏显示（包括状态栏和刘海区域），以保持与原实现一致的视觉覆盖范围。

## 变更内容

- 新增继承自 `KRView` 的自定义视图 `MyModalView`，在 `onAddToParent` 时创建全屏 `Dialog`。
- 在 `styles.xml` 中新增 `MyDialogFullScreen` 主题，通过 `windowIsFloating=false` 去除 Dialog 默认边距。
- 清除 `FLAG_LAYOUT_INSET_DECOR` 并设置沉浸式 `systemUiVisibility`，允许内容延伸到状态栏后方。
- 在 API 28 及以上设置 `layoutInDisplayCutoutMode=ALWAYS`，避免刘海设备上的高度截断（例如华为设备未设置时会损失 120px）。
- 在将视图挂载到 Dialog 前先从原父节点移除，避免抛出“指定子视图已有父节点”的 `IllegalStateException`。
- 在 `onDestroy` 时自动关闭 Dialog。

## 能力

### 新增能力

- `android-dialog-modalview`：Android 渲染层中基于 Dialog 的全屏模态容器，支持无障碍隔离和刘海区域。

### 修改的能力

- 无。

## 影响

- **模块**：`androidApp/`（示例模块）
- **平台**：仅 Android
- **修改文件**：
  - `androidApp/src/main/java/com/tencent/kuikly/android/demo/MyModalView.kt`
  - `androidApp/src/main/res/values/styles.xml`
- **API 变更**：无（仅修改示例实现）
- **破坏性变更**：无
