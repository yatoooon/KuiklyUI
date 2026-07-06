## 新增需求

### 需求：SemanticsNode 构造 SHALL 具备空安全性

仅当 `SemanticsModifierNode` 头节点和 `collapsedSemantics` 配置均非空时，系统 SHALL 构造 `SemanticsNode`。任一项缺失时，构造过程 SHALL 返回 null，而不是抛出异常。

#### 场景：遍历语义树时移除节点

- **WHEN** 正在从 `LayoutNode` 的修饰符链中移除 `SemanticsModifierNode`
- **AND** `autoInvalidateRemovedNode()` 触发并发或同步的语义树遍历
- **THEN** `SemanticsNode` 工厂函数 SHALL 返回 null，而不是抛出 NPE

#### 场景：padChain 后头指针偏移

- **WHEN** `NodeChain.updateFrom()` 调用 `padChain()` 后移除旧头节点
- **AND** `head` 属性仍指向已移除的旧头节点
- **THEN** `headToTail` 遍历 SHALL NOT 提前中止；`removeNode()` SHALL 将 `head` 同步到下一个有效节点

### 需求：语义树遍历 SHALL 以 head() 为事实来源

系统 SHALL 直接调用 `head(Nodes.Semantics)` 判断 `LayoutNode` 是否具备语义能力，而不是依赖使用缓存位掩码 `aggregateChildKindSet` 的 `has(Nodes.Semantics)`。

#### 场景：聚合位掩码与实际链状态不同步

- **WHEN** `fillOneLayerOfSemanticsWrappers` 检查子 `LayoutNode`
- **AND** 因位掩码尚未更新，`has(Nodes.Semantics)` 返回 true
- **BUT** 因实际修饰符链已不含语义节点，`head(Nodes.Semantics)` 返回 null
- **THEN** 系统 SHALL 跳过把该子节点加入语义列表，并继续递归遍历或跳过

### 需求：removeNode 后 NodeChain 头指针 SHALL 保持一致

`removeNode()` 移除 `head` 属性引用的节点后，系统 SHALL 确保 `head` 更新为链中的下一个有效节点。

#### 场景：移除当前头节点

- **WHEN** 使用当前由 `head` 引用的节点调用 `removeNode()`
- **THEN** `head` SHALL 被重新赋值为被移除节点的子节点；若不存在子节点，则指向尾节点
