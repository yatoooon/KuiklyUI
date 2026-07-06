## 新增需求

### 需求：Compose TextField 的 textDidChange 回调 SHALL 保留原生光标位置

Compose DSL 的 `CoreTextField` 收到 iOS 原生层仅携带 `text`、不含 `selection` 的 `textDidChange` 回调时，SHALL 从最后同步的原生编辑状态 `lastSyncedTextInputState` 继承正确的光标/选区位置，而不是默认为 `TextRange.Zero`（位置 0）。

#### 场景：单行 TextField 中的拼音组合文本

- **WHEN** 用户在 iOS 的 Compose 单行 TextField 中输入中文拼音，原生层在同一帧已处理携带正确选区的 `selectionChange` 后触发仅携带文本的 `textDidChange`
- **THEN** `CoreTextField` SHALL 在 `onValueChange` 中使用已由 `selectionChange` 更新的 `lastSyncedTextInputState` 选区，而不是默认为 `TextRange.Zero`
- **AND** 原生光标 SHALL 保持在正确位置，不得跳到索引 0

#### 场景：多行 TextField 中的拼音组合文本

- **WHEN** 用户在 iOS 的 Compose 多行 TextField（`maxLines > 1` 的 BasicTextField）中输入中文拼音
- **THEN** 行为 SHALL 与单行场景一致，光标 SHALL NOT 跳到索引 0

#### 场景：textDidChange 文本与 lastSyncedTextInputState 不同

- **WHEN** `textDidChange` 回调携带的 `text` 与 `lastSyncedTextInputState` 中的文本不同
- **THEN** `CoreTextField` SHALL 在 `onValueChange` 中回退到 `TextRange.Zero`，因为文本已改变，旧选区不再有效

#### 场景：非组合输入

- **WHEN** 用户直接输入单个字符，原生层同时触发携带文本和选区的 `textInputStateChange` 以及仅携带文本的 `textDidChange`
- **THEN** 现有 `pendingTextInputStateText` 去重机制 SHALL 跳过 `textDidChange`，且 SHALL NOT 进入本修复逻辑

#### 场景：Self-DSL（Pager + body()）文本输入

- **WHEN** 用户在 Self-DSL 路径而非 Compose DSL 中的 TextField 输入
- **THEN** 本修复 SHALL NOT 生效，因为 Self-DSL 使用 `InputView.didSetProp` / `TextAreaView.didSetProp` 及另一套已正确处理该问题的 `shouldSyncToNative` 逻辑
