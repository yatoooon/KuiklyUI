## 1. Compose / Core 桥接对齐

- [x] 1.1 审查 `CoreTextField` 和状态编辑插入流程，确保表情面板动作始终使用最新原始选区执行 `replace(selection.start, selection.end, shortCode)`。
- [x] 1.2 将 `Modifier.maxLength` / `Modifier.onLimitChange` 处理与渲染器计算的长度结果对齐，包括 `textInputStateChange` 和 `textLengthBeyondLimit` 返回的接受/拒绝状态。
- [x] 1.3 确认无需新增 Core API；如有必要，仅围绕 `selectionChange`、`textLengthBeyondLimit` 和 `setTextInputState` 语义进行最小桥接调整。

## 2. Android 渲染器

- [x] 2.1 更新 `core-render-android/.../KRTextFieldView.kt`，使中间插入和选区替换在 `CHARACTER`、`BYTE`、`VISUAL_WIDTH` 模式下均以替换后的原始文本校验。
- [x] 2.2 确保超限的自定义表情插入会原子拒绝整个短代码，不写入部分 token，也不破坏未受影响的前后缀。
- [x] 2.3 验证 Android 回调在接受或拒绝表情插入后，持续报告一致的已接受长度、限制状态和选区。

## 3. iOS 渲染器

- [x] 3.1 更新 `core-render-ios/.../KRTextFieldView.m`，使单行输入以代码插入表情时，在提交前根据完整短代码检查 maxLength。
- [x] 3.2 更新 `core-render-ios/.../KRTextAreaView.m`，使选区表情替换要么接受完整短代码，要么原子拒绝并保留有效的原始选区。
- [x] 3.3 对齐 iOS 在接受和拒绝表情插入时的 `textInputStateChange`、`selectionChange` 和 `textLengthBeyondLimit` 回调。

## 4. 示例与文档

- [x] 4.1 复用 `TextFieldEmojiDemo.kt`，覆盖 `CHARACTER`、`BYTE`、`VISUAL_WIDTH` 模式下的中间插入、选区替换和 maxLength 拒绝。
- [x] 4.2 保留并完善现有单行回归卡片，便于验证 iOS 光标恢复和超限拒绝。
- [x] 4.3 更新 `docs/Compose/core-components.md`，说明自定义表情与 `Modifier.maxLength` 的组合行为及 `onLimitChange` 回调语义。

## 5. 验证

- [x] 5.1 在 `TextFieldEmojiDemo` 中手动验证 Android 尾部插入、中间插入、选区替换和超限表情拒绝。
- [x] 5.2 手动验证 iOS 单行和多行输入的自定义表情 maxLength 行为，包括拒绝插入后的光标恢复。
- [x] 5.3 对 HarmonyOS 执行冒烟验证，确认作用域外平台没有编译或运行回归。
- [x] 5.4 运行模块级构建检查，至少包括 `./gradlew :compose:compileDebugKotlinAndroid` 及相关渲染器/应用验证。
- [x] 5.5 在实现前或完成前运行 `openspec validate --changes textfield-custom-emoji-maxlength --strict`。
