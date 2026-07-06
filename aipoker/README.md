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

```shell
./gradlew \
  :aipoker:packLocalJSBundleRelease \
  :aipokerMiniApp:jsMiniAppProductionWebpack \
  -PpageName=AIPokerHome \
  -Pkuikly.useLocalKsp=false
```

使用微信开发者工具打开 `aipokerMiniApp/dist`。发布前将
`project.config.json` 中的 `touristappid` 替换为正式微信小程序 AppID。
小程序预览必须使用上述 Production 任务；Development 产物未压缩，
`aipokerMiniApp.js` 会超过微信单文件 2MB 限制。
