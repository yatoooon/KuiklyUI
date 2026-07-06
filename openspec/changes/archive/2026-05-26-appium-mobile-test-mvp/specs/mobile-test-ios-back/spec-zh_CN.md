# mobile-test-ios-back

iOS 移动端自动化测试的页面返回能力：通过应用内 `nav_back` testTag 触发 `RouterModule.closePage()`，与 Android `MobileDriver.back()` API 对齐。

## 新增需求

### 需求：iOS 返回操作 SHALL 点击带 nav_back testTag 的元素

iOS 移动测试驱动 MUST 通过点击 `testTag` 为 `nav_back` 的元素实现 `back()`，MUST NOT 调用 Appium 系统返回（`mobile:back` 或等效 UIKit pop）。

#### 场景：使用 ComposeNavigationBar 的 Compose 示例页面

- **GIVEN** iOS 会话位于使用 `ComposeNavigationBar` 的 Compose 示例页面
- **AND** 该页面通过 Kuikly 导航从父页面打开
- **WHEN** 客户端调用 `MobileDriver.back()` 或 `POST /back`
- **THEN** 驱动点击 testTag 为 `nav_back` 的元素
- **AND** 应用返回上一页且不崩溃

#### 场景：使用 NavigationBar 的 Self-DSL 示例页面

- **GIVEN** iOS 会话位于使用示例 `NavigationBar` 的 Self-DSL 页面
- **AND** 返回箭头具有 `nav_back` testTag
- **WHEN** 客户端调用 `back()`
- **THEN** 驱动点击 `nav_back`
- **AND** 应用返回上一页

#### 场景：不存在 nav_back

- **GIVEN** iOS 会话位于没有 `nav_back` testTag 的页面
- **WHEN** 客户端调用 `back()`
- **THEN** 驱动返回表示未找到 `nav_back` 的错误
- **AND** 错误消息建议添加 testTag 或使用 `restartApp()`

### 需求：Android 返回操作 SHALL 继续使用系统返回

Android 上的 `back()` MUST 继续通过 Appium `driver.back()` 使用系统返回键。

#### 场景：Android 页面导航

- **GIVEN** Android 会话具有活动页面栈
- **WHEN** 客户端调用 `back()`
- **THEN** 驱动调用 Appium 系统返回
- **AND** 应用执行默认返回行为（弹出页面或由 BackHandler 消费）

### 需求：HTTP 服务 SHALL 暴露 POST /back

移动测试 HTTP 服务 MUST 提供 `POST /back`，并将其委托给活动会话的 `MobileDriver.back()`。

#### 场景：通过 HTTP 执行 iOS 返回

- **GIVEN** 存在活动的 iOS 移动测试会话
- **WHEN** 客户端发送空请求体的 `POST /back`
- **THEN** 点击 `nav_back` 后服务返回 `{"ok": true}`
- **OR** 缺少 `nav_back` 时返回 `{"ok": false, "error": "..."}`

### 需求：iOS nav_back SHALL 暴露在无障碍树中

示例导航栏在返回控件上设置 `testTag("nav_back")` 时，iOS 渲染层 MUST 将该叶子节点暴露为无障碍元素，使 XCUITest 和 `MobileDriver.back()` 可以找到它。

#### 场景：渲染修复后 nav_back 可见

- **GIVEN** iOS 调试构建在 NavigationBar Image 上设置了 nav_back testTag
- **WHEN** 在子页面抓取页面源
- **THEN** 存在名称或标识符包含 `nav_back` 的无障碍节点
