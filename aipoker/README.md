# AIPoker

`aipoker` 是独立于上游 `demo` 的产品业务模块。Android、iOS 和微信小程序共享
`commonMain` 页面代码，不依赖 `demo` 的页面、资源或路由。

## 入口

- Kuikly 页面名：`AIPokerHome`
- Android namespace：`com.aipoker.shared`
- iOS framework：`AIPokerShared`
- JS bundle：`aipoker.js`
- 产品 Bundle ID / Application ID：`com.aipoker.app`

## 构建业务模块

在仓库根目录执行以下命令，一次构建 Android、iOS Simulator 和微信小程序
Production 产物：

```shell
./aipoker/build-all.sh
```

也可以只构建指定端：

```shell
./aipoker/build-all.sh verify
./aipoker/build-all.sh android
./aipoker/build-all.sh ios
./aipoker/build-all.sh miniapp
```

`verify` 会先运行领域与训练状态单元测试，再构建全部支持端，适合作为提交前
门禁。`android` 生成 Debug APK，`ios` 编译 iOS Simulator Arm64 共享代码，
`miniapp` 生成微信小程序 Production 产物。脚本任一端失败时立即停止并返回
非零退出码。

平台宿主必须以 `AIPokerHome` 作为首个页面，并只依赖 `:aipoker`，不要依赖
`:demo`。

## Android

```shell
./gradlew :aipokerAndroidApp:assembleDebug
```

APK 位于：
`aipokerAndroidApp/build/outputs/apk/debug/aipokerAndroidApp-debug.apk`。

## iOS

首次运行：

```shell
./gradlew :aipoker:podspec :aipoker:generateDummyFramework
cd aipokerIosApp
pod install
open AIPoker.xcworkspace
```

在 Xcode 中运行 `AIPoker` scheme。CocoaPods 会在构建时自动编译
`AIPokerShared` Kotlin Framework。

仓库当前默认使用 Kotlin 2.1.21 和 Gradle 7.6.3。iOS 的 CocoaPods 构建脚本
固定使用 JDK 17，避免 Xcode 环境中的新版本 JDK 与当前 Gradle 不兼容。
修改 `Podfile` 后应重新执行 `pod install`。

## 微信小程序

构建小程序 Production 产物：

```shell
./gradlew :aipokerMiniApp:jsMiniAppProductionWebpack \
  -PpageName=AIPokerHome
```

该任务会先执行 `:aipoker:jsBrowserProductionWebpack` 构建最新业务
Bundle，再将以下产物复制到小程序目录：

- `aipokerMiniApp/dist/business/aipoker.js`
- `aipokerMiniApp/dist/lib/aipokerMiniApp.js`

使用微信开发者工具导入 `aipokerMiniApp/dist`，并在
`aipokerMiniApp/project.config.json` 中配置有权限的正式或测试 AppID。
页面入口已固定为 `AIPokerHome`。

修改 `aipoker` Kotlin 代码后需要重新执行上述命令。如果微信开发者工具
仍显示旧页面，先确认 `dist/business/aipoker.js` 的修改时间已更新，然后在
开发者工具中选择“清缓存 → 清除全部缓存”，再重新编译。

小程序预览必须使用上述 Production 任务；Development 产物未压缩，
`aipokerMiniApp.js` 可能超过微信单文件 2MB 限制。

## 跨端屏幕适配约定

`aipoker` 页面统一使用以下适配策略：

- 以 375dp 设计稿宽度为基准，尺寸和字号按内容宽度等比例缩放。
- 页面根滚动容器使用 `pageViewWidth`、`pageViewHeight` 占满宿主容器；
  内容只约束宽度，高度由内容自然撑开并纵向滚动。
- 内容宽度最大为 600dp；更宽的平板、桌面或 Web 窗口居中显示，避免无限放大。
- `safeAreaInsets` 使用端侧提供的实际值，不参与设计稿比例缩放。
- 新页面和新增组件应复用同一适配方法，不按屏幕高度缩放，也不要硬编码设备尺寸。

当前布局适配参数定义在
`AIPokerHomePage.kt` 的 `DESIGN_WIDTH`、`MAX_CONTENT_WIDTH`、`contentWidth`
和 `scaled` 中。策略参数统一由 `PreflopStrategyProfiles` 提供，训练状态由
`PreflopTrainingReducer` 管理。后续页面不得复制策略参数或在 UI 中直接维护
答题状态。
