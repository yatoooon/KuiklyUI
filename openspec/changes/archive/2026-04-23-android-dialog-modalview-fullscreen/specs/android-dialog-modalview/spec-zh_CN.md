## 新增需求

### 需求：ModalView 在 Android 上 SHALL 真正全屏显示

基于 Dialog 的 ModalView SHALL 覆盖整个屏幕，包括状态栏、导航栏和显示裁切（刘海）区域。

#### 场景：在标准设备上全屏覆盖

- **WHEN** 在无刘海设备上显示 ModalView
- **THEN** Dialog Window 的尺寸 SHALL 等于完整显示区域尺寸（例如 1080×2412）

#### 场景：在刘海设备上全屏覆盖

- **WHEN** 在有显示裁切区域的设备上显示 ModalView
- **THEN** Dialog Window SHALL 延伸到裁切区域，且 SHALL NOT 被限制在安全区域内

### 需求：ModalView SHALL 隔离无障碍焦点

模态框可见期间，Dialog Window SHALL 阻止屏幕阅读器访问底层 Activity 内容。

#### 场景：在模态框内使用 TalkBack 导航

- **WHEN** 启用 TalkBack 并显示 ModalView
- **THEN** 滑动导航 SHALL 仅限于模态框内的元素
- **AND** 底层 Activity 元素 SHALL NOT 获得焦点

### 需求：ModalView SHALL 自动管理 Dialog 生命周期

ModalView SHALL 在加入视图树时创建 Dialog，并在销毁时将其关闭。

#### 场景：挂载时创建 Dialog

- **WHEN** ModalView 被添加到父节点
- **THEN** 系统 SHALL 创建并显示一个全屏 Dialog
- **AND** 在将 ModalView 设为 Dialog 内容之前，SHALL 先把它从原父节点移除

#### 场景：销毁时关闭 Dialog

- **WHEN** ModalView 收到 `onDestroy` 事件
- **THEN** 关联的 Dialog SHALL 被关闭
- **AND** Dialog 引用 SHALL 被清除以防止泄漏

### 需求：ModalView SHALL 使用非浮动 Dialog 主题

Dialog SHALL 使用设置了 `windowIsFloating=false` 的自定义主题，以消除默认边距和最小宽度约束。

#### 场景：应用主题

- **WHEN** 创建 Dialog
- **THEN** Dialog SHALL 使用 `MyDialogFullScreen` 主题
- **AND** Window SHALL NOT 具有浮动行为或默认内边距
