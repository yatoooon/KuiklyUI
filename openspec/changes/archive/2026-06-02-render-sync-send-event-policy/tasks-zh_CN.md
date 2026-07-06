## 1. iOS 策略对齐

- [x] 1.1 为 `KuiklyRenderViewControllerBaseDelegator` 新增 `-syncSendEvent:`。
- [x] 1.2 让 delegator 的 `sendWithEvent:data:` 在转发前确定同步策略。
- [x] 1.3 为 `KuiklyRenderView` 新增 `sendWithEvent:data:sync:`。
- [x] 1.4 为 `KuiklyRenderCore` 新增 `sendWithEvent:data:sync:`。
- [x] 1.5 使 `onBackPressedWithCompletion:` 使用策略控制的事件路径。
- [ ] 1.6 构建并验证 iOS 渲染事件派发行为。

## 2. HarmonyOS 宿主/delegator 对齐

- [x] 2.1 新增 ArkTS 宿主覆盖点 `syncSendEvent(event)`。
- [x] 2.2 新增 ArkTS 显式派发辅助函数 `sendEventSync(...)`。
- [x] 2.3 新增 NAPI `sendEventSync` 桥接。
- [x] 2.4 为 `IKRRenderView`、`KRRenderView` 和 `KRRenderCore` 新增显式同步重载。
- [x] 2.5 通过宿主策略/显式同步通路转发兼容辅助入口。
- [ ] 2.6 构建并验证 HarmonyOS 渲染事件派发行为。

## 3. HarmonyOS 根尺寸白屏缓解

- [x] 3.1 修改 HarmonyOS 默认 `syncSendEvent` 策略，不再由 SDK 默认硬编码同步 `rootViewSizeDidChanged`。
- [x] 3.2 仅当 `syncSendEvent(KRRootViewSizeDidChangedEventKey)` 返回 `true` 时，才由 `KRNativeRenderController.ets` 在 `onSizeChange` 提前同步处理尺寸。
- [x] 3.3 禁用 HarmonyOS 可选同步路径时，保留 `onAreaChange` 作为完整回退路径。
- [x] 3.4 提供业务/示例对 `syncSendEvent(rootViewSizeDidChanged)` 的覆盖示例。
- [x] 3.5 删除调查期间添加的 HarmonyOS 临时诊断日志。

## 4. 兼容性与审查

- [x] 4.1 保留现有 `sendEvent` / `sendWithEvent:data:` 兼容入口。
- [x] 4.2 除非宿主为其他事件选择启用，否则默认同步策略仅包含 `onBackPressed`。
- [ ] 4.3 审查头文件/协议声明，清理重复或样式问题。
- [ ] 4.4 对变更平台运行适合仓库的验证。
- [ ] 4.5 运行 `openspec validate --change render-sync-send-event-policy --strict`。
