## 1. 修复 NodeChain 头指针

- [x] 1.1 修改 `NodeChain.removeNode()`，在被移除节点是当前头节点时同步 `head` 属性。
- [x] 1.2 确保断开连接后将 `head` 重新赋值为 `child ?: tail`。

## 2. SemanticsNode 空安全重构

- [x] 2.1 将 `SemanticsNode(layoutNode, mergingEnabled)` 工厂函数的返回类型改为可空的 `SemanticsNode?`。
- [x] 2.2 更新 `SemanticsOwner.unmergedRootSemanticsNode`，安全处理可空返回值。
- [x] 2.3 更新 `fillOneLayerOfSemanticsWrappers`，使用 `head()` 而不是 `has()` 检查语义节点是否存在。
- [x] 2.4 确保 `compose/ui/semantics/` 中所有 `SemanticsNode()` 调用点均处理可空结果。

## 3. 清理与验证

- [x] 3.1 删除缺陷调查期间加入 `SemanticsNode.kt`、`LayoutNode.kt`、`NodeChain.kt` 和 `KuiklySemantisHandler.kt` 的临时 KLog。
- [x] 3.2 运行 `./gradlew :compose:compileDebugKotlinAndroid` 编译 `compose` 模块。
- [ ] 3.3 运行 Android 示例，确认语义树行为没有回归。

## 4. 发布本地 Maven 产物进行集成测试

- [x] 4.1 运行 `./gradlew :core:publishToMavenLocal :compose:publishToMavenLocal`。
- [ ] 4.2 验证业务项目能用本地 SNAPSHOT 复现崩溃并确认修复有效。
