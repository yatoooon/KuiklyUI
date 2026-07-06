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

```shell
./gradlew :aipoker:compileDebugKotlinAndroid
./gradlew :aipoker:compileKotlinIosSimulatorArm64
```

小程序业务 Bundle：

```shell
./gradlew :aipoker:packLocalJSBundleDebug \
  -PpageName=AIPokerHome \
  -Pkuikly.useLocalKsp=false
```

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

项目当前使用 Kotlin 1.7.x，iOS 的 CocoaPods 构建脚本会固定使用 JDK 17。
修改 `Podfile` 后应重新执行 `pod install`，不要让 Xcode 使用 JDK 25
执行 Gradle。

## 微信小程序

构建小程序 Production 产物：

```shell
./gradlew :aipokerMiniApp:jsMiniAppProductionWebpack \
  -PpageName=AIPokerHome \
  -Pkuikly.useLocalKsp=false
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
