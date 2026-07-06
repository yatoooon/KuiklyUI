## 需求

### 需求：Core 文本输入状态载荷

系统 SHALL 定义 `TextInputState` 载荷，用于 Compose DSL、Self-DSL、Core 视图和渲染视图之间通信。载荷包含原始文本、选区起止位置、可选的组合文本起止位置及可选的长度元数据。

#### 场景：Android 报告文本输入状态

- **WHEN** Android `EditText` 的文本或选区变化
- **THEN** 渲染器 SHALL 发出原始文本、选区起止位置，并在可用时携带组合文本元数据

#### 场景：iOS 报告文本输入状态

- **WHEN** iOS `UITextView` 或 `UITextField` 的文本或选区变化
- **THEN** 渲染器 SHALL 发出原始文本、选区起止位置，并在可用时携带组合文本元数据

#### 场景：HarmonyOS 报告文本输入状态

- **WHEN** HarmonyOS 文本输入的文本或选区变化
- **THEN** 渲染器 SHALL 发出原始文本和选区起止位置；组合文本 API 不可用时 SHALL 报告空组合区间

#### 场景：Web 报告文本输入状态

- **WHEN** Web input 或 textarea 收到输入、选区或组合文本事件
- **THEN** 渲染器 SHALL 发出原始文本、选区起止位置，并在可用时携带组合文本元数据

#### 场景：小程序报告文本输入状态

- **WHEN** 小程序 input 文本变化
- **THEN** 渲染器 SHALL 发出原始文本和尽力获取的选区元数据；不可用时组合区间为空

#### 场景：macOS 报告文本输入状态

- **WHEN** macOS 文本输入的文本或选区变化
- **THEN** 渲染器 SHALL 发出原始文本、选区起止位置，并在可用时携带组合文本元数据

### 需求：原子更新文本与选区

Core 输入视图 SHALL 支持原子设置原始文本和选区，使程序化更新不会在未要求时把光标移到末尾。

#### 场景：Android 接收程序化状态

- **WHEN** Kotlin 在 Android 上设置 `TextInputState(text = "abc", selectionStart = 1, selectionEnd = 1)`
- **THEN** 原生输入框 SHALL 显示 `abc`，并将光标置于原始索引 `1`

#### 场景：iOS 接收程序化状态

- **WHEN** Kotlin 在 iOS 上设置 `TextInputState(text = "abc", selectionStart = 1, selectionEnd = 1)`
- **THEN** 原生输入框 SHALL 显示 `abc`，并将光标置于原始索引 `1`

#### 场景：HarmonyOS 接收程序化状态

- **WHEN** Kotlin 在 HarmonyOS 上设置 `TextInputState`
- **THEN** 在平台选区 API 允许的范围内，原生输入框 SHALL 一致地更新文本和选区

#### 场景：Web 接收程序化状态

- **WHEN** Kotlin 在 Web 上设置 `TextInputState`
- **THEN** input 值及 `selectionStart` / `selectionEnd` SHALL 与原始状态一致

#### 场景：小程序接收程序化状态

- **WHEN** Kotlin 在小程序上设置 `TextInputState`
- **THEN** input SHALL 更新文本，并在运行时暴露选区 API 时应用选区

#### 场景：macOS 接收程序化状态

- **WHEN** Kotlin 在 macOS 上设置 `TextInputState`
- **THEN** 在平台选区 API 允许的范围内，原生输入框 SHALL 一致地更新文本和选区

### 需求：TextFieldValue 选区兼容

Compose 基于值的 TextField API 与原生输入视图同步时，SHALL 保留 `TextFieldValue.text`、`TextFieldValue.selection` 和 `TextFieldValue.composition`。

#### 场景：Android TextFieldValue 移动光标

- **WHEN** 用户点击 Android 基于值的 TextField 中间位置
- **THEN** `onValueChange` SHALL 收到文本不变、选区已更新的 `TextFieldValue`

#### 场景：iOS TextFieldValue 移动光标

- **WHEN** 用户点击 iOS 基于值的 TextField 中间位置
- **THEN** `onValueChange` SHALL 收到文本不变、选区已更新的 `TextFieldValue`

#### 场景：HarmonyOS TextFieldValue 移动光标

- **WHEN** 用户在 HarmonyOS 上改变光标位置
- **THEN** 平台报告选区时，`onValueChange` SHALL 收到更新后的选区

#### 场景：Web TextFieldValue 移动光标

- **WHEN** 用户在 Web 上改变光标位置
- **THEN** `onValueChange` SHALL 收到更新后的选区

#### 场景：小程序 TextFieldValue 移动光标

- **WHEN** 用户在小程序中改变光标位置
- **THEN** 运行时报告选区时，`onValueChange` SHALL 收到更新后的选区

#### 场景：macOS TextFieldValue 移动光标

- **WHEN** 用户在 macOS 上改变光标位置
- **THEN** 平台报告选区时，`onValueChange` SHALL 收到更新后的选区

### 需求：基于状态的 Compose TextField 编辑

Compose DSL SHALL 在 Kuikly 包中提供 `TextFieldState` API，包括 `rememberTextFieldState` 和 `edit {}` 操作，用于插入、替换、删除、追加、放置光标及更新选区。

#### 场景：Android 状态编辑在光标处插入

- **WHEN** 业务在 Android 上调用 `state.edit { insert(selection.start, "[smile]") }`
- **THEN** 短代码 SHALL 插入当前原始光标位置

#### 场景：iOS 状态编辑在光标处插入

- **WHEN** 业务在 iOS 上调用 `state.edit { insert(selection.start, "[smile]") }`
- **THEN** 短代码 SHALL 插入当前原始光标位置

#### 场景：HarmonyOS 状态编辑在光标处插入

- **WHEN** 业务在 HarmonyOS 上调用 `state.edit { insert(selection.start, "[smile]") }`
- **THEN** 选区可用时，短代码 SHALL 插入当前原始光标位置

#### 场景：Web 状态编辑在光标处插入

- **WHEN** 业务在 Web 上调用 `state.edit { insert(selection.start, "[smile]") }`
- **THEN** 短代码 SHALL 插入当前原始光标位置

#### 场景：小程序状态编辑在光标处插入

- **WHEN** 业务在小程序中调用 `state.edit { insert(selection.start, "[smile]") }`
- **THEN** 短代码 SHALL 插入当前已知的最佳原始光标位置

#### 场景：macOS 状态编辑在光标处插入

- **WHEN** 业务在 macOS 上调用 `state.edit { insert(selection.start, "[smile]") }`
- **THEN** 选区可用时，短代码 SHALL 插入当前原始光标位置

### 需求：Self-DSL 文本输入状态绑定

Self-DSL 的 `Input` 和 `TextArea` SHALL 通过 `TextInputState` 方法/事件暴露语义化状态绑定，同时保持现有 `textDidChange`、`cursorIndex` 和 `setCursorIndex` API 兼容。

#### 场景：Android Self-DSL 状态绑定

- **WHEN** Self-DSL 将 `TextInputState` 绑定到 Android 输入框
- **THEN** 文本和选区 SHALL 通过状态变化事件保持同步

#### 场景：iOS Self-DSL 状态绑定

- **WHEN** Self-DSL 将 `TextInputState` 绑定到 iOS 输入框
- **THEN** 文本和选区 SHALL 通过状态变化事件保持同步

#### 场景：HarmonyOS Self-DSL 状态绑定

- **WHEN** Self-DSL 将 `TextInputState` 绑定到 HarmonyOS 输入框
- **THEN** 文本和可用选区 SHALL 通过状态变化事件保持同步

#### 场景：Web Self-DSL 状态绑定

- **WHEN** Self-DSL 将 `TextInputState` 绑定到 Web 输入框
- **THEN** 文本和选区 SHALL 通过状态变化事件保持同步

#### 场景：小程序 Self-DSL 状态绑定

- **WHEN** Self-DSL 将 `TextInputState` 绑定到小程序输入框
- **THEN** 文本和可用选区 SHALL 通过状态变化事件保持同步

#### 场景：macOS Self-DSL 状态绑定

- **WHEN** Self-DSL 将 `TextInputState` 绑定到 macOS 输入框
- **THEN** 文本和可用选区 SHALL 通过状态变化事件保持同步

### 需求：现有文本输入 API 向后兼容

现有纯文本 TextField、`textDidChange`、`cursorIndex`、`setCursorIndex`、`Modifier.textPostProcessor` 和 `InputAttr.textPostProcessor` 行为 SHALL 保持兼容。

#### 场景：Android 现有表情示例仍有效

- **WHEN** 现有 Android 表情示例使用 `Modifier.textPostProcessor("input")`
- **THEN** 通过 `ImageSpan` 渲染短代码 SHALL 继续正常工作

#### 场景：iOS 现有文本输入仍有效

- **WHEN** 现有 iOS 文本输入仅使用 `text` 和 `textDidChange`
- **THEN** 文本输入行为 SHALL 保持不变

#### 场景：HarmonyOS 现有文本输入仍有效

- **WHEN** 现有 HarmonyOS 文本输入仅使用 `text` 和 `textDidChange`
- **THEN** 文本输入行为 SHALL 保持不变

#### 场景：Web 现有文本输入仍有效

- **WHEN** 现有 Web 文本输入仅使用 `text` 和 `textDidChange`
- **THEN** 文本输入行为 SHALL 保持不变

#### 场景：小程序现有文本输入仍有效

- **WHEN** 现有小程序文本输入仅使用 `text` 和 `textDidChange`
- **THEN** 文本输入行为 SHALL 保持不变

#### 场景：macOS 现有文本输入仍有效

- **WHEN** 现有 macOS 文本输入仅使用 `text` 和 `textDidChange`
- **THEN** 文本输入行为 SHALL 保持不变
