## 新增需求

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
