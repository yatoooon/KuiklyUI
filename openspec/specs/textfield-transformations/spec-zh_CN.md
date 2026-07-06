## 需求

### 需求：InputTransformation 过滤原始用户输入

Compose DSL 基于状态的 TextField SHALL 支持 `InputTransformation`，在把原始用户编辑提交到 `TextFieldState` 前对其进行转换或拒绝。

#### 场景：Android 最大长度转换

- **WHEN** Android 用户输入超过 `InputTransformation.maxLength(10)`
- **THEN** 多出的原始输入 SHALL 在状态提交前被拒绝或截断

#### 场景：iOS 最大长度转换

- **WHEN** iOS 用户输入超过 `InputTransformation.maxLength(10)`
- **THEN** 多出的原始输入 SHALL 在状态提交前被拒绝或截断

#### 场景：HarmonyOS 最大长度转换

- **WHEN** HarmonyOS 用户输入超过 `InputTransformation.maxLength(10)`
- **THEN** 多出的原始输入 SHALL 在状态提交前被拒绝或截断

#### 场景：Web 最大长度转换

- **WHEN** Web 用户输入超过 `InputTransformation.maxLength(10)`
- **THEN** 多出的原始输入 SHALL 在状态提交前被拒绝或截断

#### 场景：小程序最大长度转换

- **WHEN** 小程序用户输入超过 `InputTransformation.maxLength(10)`
- **THEN** 多出的原始输入 SHALL 在状态提交前被拒绝或截断

#### 场景：macOS 最大长度转换

- **WHEN** macOS 用户输入超过 `InputTransformation.maxLength(10)`
- **THEN** 多出的原始输入 SHALL 在状态提交前被拒绝或截断

### 需求：OutputTransformation 保留原始状态

Compose DSL 基于状态的 TextField SHALL 支持 `OutputTransformation`，在不修改 `TextFieldState.text` 的情况下改变显示内容。

#### 场景：Android 格式化显示保留原始状态

- **WHEN** Android 将 `13800138000` 显示为 `138 0013 8000`
- **THEN** `TextFieldState.text` SHALL 保持为 `13800138000`

#### 场景：iOS 格式化显示保留原始状态

- **WHEN** iOS 将 `13800138000` 显示为 `138 0013 8000`
- **THEN** `TextFieldState.text` SHALL 保持为 `13800138000`

#### 场景：HarmonyOS 格式化显示保留原始状态

- **WHEN** HarmonyOS 显示格式化文本
- **THEN** `TextFieldState.text` SHALL 保持未格式化的原始文本

#### 场景：Web 格式化显示保留原始状态

- **WHEN** Web 显示格式化文本
- **THEN** `TextFieldState.text` SHALL 保持未格式化的原始文本

#### 场景：小程序格式化显示保留原始状态

- **WHEN** 小程序显示格式化文本
- **THEN** `TextFieldState.text` SHALL 保持未格式化的原始文本

#### 场景：macOS 格式化显示保留原始状态

- **WHEN** macOS 显示格式化文本
- **THEN** `TextFieldState.text` SHALL 保持未格式化的原始文本

### 需求：文本后处理器转换桥接

系统 SHALL 提供转换桥接，把 Kuikly 文本后处理器名称映射到输出渲染，同时在状态中保留原始短代码文本。

#### 场景：Android 桥接使用现有 ImageSpan 路径

- **WHEN** `TextPostProcessorOutputTransformation("input")` 在 Android 上处理 `[smile]`
- **THEN** 现有 `KRTextFieldView` 后处理路径 SHALL 显示 `ImageSpan`，原始状态仍为 `[smile]`

#### 场景：iOS 桥接使用 attachment 路径

- **WHEN** `TextPostProcessorOutputTransformation("input")` 在 iOS 上处理 `[smile]`
- **THEN** 渲染器 SHALL 显示 `NSTextAttachment`，并为回调恢复原始 `[smile]`

#### 场景：HarmonyOS 桥接处理不支持的图片 span

- **WHEN** 尚未支持图片 span 的 HarmonyOS 处理 `[smile]`
- **THEN** 渲染器 SHALL 保留原始文本，且 SHALL NOT 破坏输入状态

#### 场景：Web 桥接处理显示输出

- **WHEN** `TextPostProcessorOutputTransformation("input")` 在 Web 上处理 `[smile]`
- **THEN** 渲染器 SHALL 在支持时显示转换后内容，并为回调保留原始文本

#### 场景：小程序桥接处理显示输出

- **WHEN** `TextPostProcessorOutputTransformation("input")` 在小程序中处理 `[smile]`
- **THEN** 渲染器 SHALL 保留原始文本，并在运行时支持时应用显示转换

#### 场景：macOS 桥接使用可用的 attachment 路径

- **WHEN** `TextPostProcessorOutputTransformation("input")` 在 macOS 上处理 `[smile]`
- **THEN** 渲染器 SHALL 在支持时显示 attachment 内容，并为回调恢复原始 `[smile]`

### 需求：表情插入使用当前选区

自定义表情插入 SHALL 使用当前原始选区，替换选中的原始范围，或在原始光标位置插入。

#### 场景：Android 表情替换选区

- **WHEN** Android 选区覆盖原始文本 `abc`，业务插入 `[smile]`
- **THEN** 原始状态 SHALL 将 `abc` 替换为 `[smile]`

#### 场景：iOS 表情替换选区

- **WHEN** iOS 选区覆盖原始文本 `abc`，业务插入 `[smile]`
- **THEN** 原始状态 SHALL 将 `abc` 替换为 `[smile]`

#### 场景：HarmonyOS 表情在光标处插入

- **WHEN** HarmonyOS 已知光标位置，业务插入 `[smile]`
- **THEN** 原始状态 SHALL 在该位置插入 `[smile]`

#### 场景：Web 表情替换选区

- **WHEN** Web 选区覆盖原始文本 `abc`，业务插入 `[smile]`
- **THEN** 原始状态 SHALL 将 `abc` 替换为 `[smile]`

#### 场景：小程序表情使用已知最佳光标位置

- **WHEN** 小程序具有已知最佳光标位置，业务插入 `[smile]`
- **THEN** 原始状态 SHALL 在该位置插入 `[smile]`

#### 场景：macOS 表情在光标处插入

- **WHEN** macOS 已知光标位置，业务插入 `[smile]`
- **THEN** 原始状态 SHALL 在该位置插入 `[smile]`

### 需求：删除表情时保留短代码边界

显示输出将一个短代码表示为单个可视表情 token 时，如果原始文本与显示内容之间存在映射，删除该 token SHALL 从原始状态中移除完整短代码。

#### 场景：Android 删除 ImageSpan token

- **WHEN** 用户删除 Android 上表示 `[smile]` 的 `ImageSpan`
- **THEN** 原始状态 SHALL 移除完整 `[smile]` 短代码

#### 场景：iOS 删除 attachment token

- **WHEN** 用户删除 iOS 上表示 `[smile]` 的 attachment
- **THEN** 原始状态 SHALL 移除完整 `[smile]` 短代码

#### 场景：HarmonyOS 以文本方式删除不支持的 token

- **WHEN** HarmonyOS 缺少可视 token 映射，用户删除短代码文本
- **THEN** 原始状态 SHALL 保持为有效文本，且 SHALL NOT 发出 attachment 占位符

#### 场景：Web 删除转换后的 token

- **WHEN** Web 存在表情 token 的原始/显示映射，用户删除该 token
- **THEN** 原始状态 SHALL 移除完整短代码

#### 场景：小程序删除短代码文本

- **WHEN** 小程序缺少可视 token 映射，用户删除短代码文本
- **THEN** 原始状态 SHALL 保持为有效文本，且 SHALL NOT 发出 attachment 占位符

#### 场景：macOS 删除 attachment token

- **WHEN** macOS 存在 `[smile]` 的 attachment 映射，用户删除该 token
- **THEN** 原始状态 SHALL 移除完整短代码

### 需求：现有后处理器用法保持兼容

引入转换 API 后，现有 `Modifier.textPostProcessor(processor)` 和 `InputAttr.textPostProcessor(processor)` 用法 SHALL 继续受支持。

#### 场景：Android 当前 Compose 表情示例保持兼容

- **WHEN** `TextFieldEmojiDemo` 在 Android 上使用 `Modifier.textPostProcessor("input")`
- **THEN** 示例 SHALL 继续渲染短代码表情图片

#### 场景：iOS 后处理器兼容

- **WHEN** 现有 iOS 文本渲染使用 `textPostProcessor`
- **THEN** 现有文本后处理行为 SHALL 继续可用

#### 场景：HarmonyOS 后处理器兼容

- **WHEN** 现有 HarmonyOS 文本渲染使用 `textPostProcessor`
- **THEN** 现有行为 SHALL 继续可用；不支持时应安全地不执行操作

#### 场景：Web 后处理器兼容

- **WHEN** 现有 Web 文本渲染使用 `textPostProcessor`
- **THEN** 现有行为 SHALL 继续可用

#### 场景：小程序后处理器兼容

- **WHEN** 现有小程序文本渲染使用 `textPostProcessor`
- **THEN** 现有行为 SHALL 继续可用

#### 场景：macOS 后处理器兼容

- **WHEN** 现有 macOS 文本渲染使用 `textPostProcessor`
- **THEN** 现有行为 SHALL 继续可用

### 需求：自定义表情插入 SHALL 遵守渲染器侧 maxLength

Compose `TextField` 同时使用自定义表情渲染和 `Modifier.maxLength` 时，系统 SHALL 根据执行 `replace(selection.start, selection.end, shortCode)` 后的原始文本计算长度，并 SHALL 使用当前渲染器的 `CHARACTER`、`BYTE` 或 `VISUAL_WIDTH` 策略。

#### 场景：Android 中间插入未超过剩余 CHARACTER 配额

- **WHEN** Android `TextField` 的选区位于原始文本中间，业务通过 `replace(...)` 插入 `[smile]`，且仍有 `CHARACTER` 配额
- **THEN** 渲染器 SHALL 在该原始选区插入完整短代码，并通过 `textInputStateChange.length` 报告接受后的长度

#### 场景：Android 中间插入超过剩余 BYTE 配额

- **WHEN** 在原始文本中间插入 `[smile]` 会超过剩余 `BYTE` 配额
- **THEN** 渲染器 SHALL 拒绝整个短代码，保持未受影响的原始前后缀不变，并 SHALL 发出 `textLengthBeyondLimit`

#### 场景：Android 选区替换使用 VISUAL_WIDTH 结果

- **WHEN** Android `TextField` 在 `VISUAL_WIDTH` 模式下用 `[smile]` 替换原始选区
- **THEN** 渲染器 SHALL 先按视觉宽度策略计算结果文本，再决定是否接受替换

#### 场景：iOS 单行中间插入超过剩余 BYTE 配额

- **WHEN** iOS 单行 `TextField` 在原始文本中间插入 `[smile]`，且会超过剩余 `BYTE` 配额
- **THEN** 渲染器 SHALL 拒绝整个短代码、保持原始文本不变，并 SHALL 返回有效的原始选区

#### 场景：iOS 选区替换未超过 CHARACTER 配额

- **WHEN** iOS `TextField` 或 `TextArea` 用 `[smile]` 替换原始选区，结果仍在 `CHARACTER` 配额内
- **THEN** 渲染器 SHALL 接受完整替换，并通过 `textInputStateChange` 返回接受后的原始文本和选区

### 需求：maxLength 限制下的自定义表情短代码插入 SHALL 具有原子性

业务动作插入 `[smile]` 等自定义表情短代码时，系统 SHALL 将短代码视为一次原子编辑；maxLength 拒绝该编辑时 SHALL NOT 写入部分短代码。

#### 场景：Android 超限插入不写入部分 token

- **WHEN** 短代码无法完整放入 Android `TextField` 的剩余 maxLength 配额
- **THEN** 原始文本 SHALL NOT 包含 `[smi` 等部分 token，且之前的原始文本 SHALL 保持完整

#### 场景：iOS 超限插入不写入部分 token

- **WHEN** 短代码无法完整放入 iOS `TextField` 或 `TextArea` 的剩余 maxLength 配额
- **THEN** 原始文本 SHALL NOT 包含部分 token，且之前的原始文本 SHALL 保持完整

### 需求：限制回调 SHALL 反映渲染器计算的表情长度

`Modifier.onLimitChange` 和 `textLengthBeyondLimit` SHALL 继续报告渲染器计算的自定义表情输入长度，而不是 Kotlin 侧估算的字符串长度。

#### 场景：Android 报告渲染器计算的自定义表情长度

- **WHEN** Android 在 `Modifier.maxLength` 下接受或拒绝自定义表情插入
- **THEN** `onLimitChange` SHALL 使用渲染器回调返回的长度，且 `limit = true` SHALL 表示长度已达到或超过配置限制

#### 场景：iOS 报告渲染器计算的自定义表情长度

- **WHEN** iOS 在 `Modifier.maxLength` 下接受或拒绝自定义表情插入
- **THEN** `onLimitChange` SHALL 使用渲染器回调返回的长度，且 `limit = true` SHALL 表示长度已达到或超过配置限制

### 需求：TextField 表情示例 SHALL 覆盖受 maxLength 限制的选区编辑

Compose 自定义表情输入示例 SHALL 复用 `TextFieldEmojiDemo.kt`，并 SHALL 覆盖 maxLength 下的中间插入、选区替换和单行输入回归场景。

#### 场景：示例覆盖 Android 选区感知的表情限制

- **WHEN** 开发者在 Android 上打开 `TextFieldEmojiDemo.kt` 验证
- **THEN** 示例 SHALL 包含中间插入、选区替换及 `CHARACTER` / `BYTE` / `VISUAL_WIDTH` 长度模式

#### 场景：示例覆盖 iOS 单行回归

- **WHEN** 开发者在 iOS 上打开 `TextFieldEmojiDemo.kt` 验证
- **THEN** 示例 SHALL 包含用于验证自定义表情插入、限制拒绝和光标恢复的单行场景
