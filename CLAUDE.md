# CLAUDE.md

此文件为 Claude Code (claude.ai/code) 在此代码库中工作时提供指导。

## 项目概览
KuiklyUI 是腾讯开发的综合性跨平台 UI 框架，基于 Kotlin Multiplatform 构建。支持从单一代码库开发 Android、iOS、HarmonyOS、Web 和小程序应用。

## 架构

### 核心模块
- **core**: 跨平台核心模块，包含响应式 UI、布局算法和 Bridge 通信
  - `commonMain`: 共享的跨平台接口
  - `androidMain`: Android 平台实现（输出 .aar）
  - `iosMain`: iOS 平台实现（输出 .framework）
  - `ohosArm64Main`: HarmonyOS 平台实现（输出 .so）
  - `jsMain`: Web 和小程序实现（输出 .js）
  - `jvmMain`: 通用 JVM 平台代码（输出 .jar）

- **compose**: 跨平台 Compose UI 实现
  - 基于 Jetpack Compose 1.7.3 修改
  - 包命名空间：`com.tencent.kuikly.compose`

- **core-render-[platform]**: 平台特定渲染模块
  - `core-render-android`: Android 渲染器
  - `core-render-ios`: iOS 渲染器
  - `core-render-ohos`: HarmonyOS 渲染器
  - `core-render-web`: Web/小程序渲染器

- **core-annotations**: 业务注解，如 @Page
- **core-ksp**: 用于代码生成的注解处理器
- **demo**: 示例实现和测试代码

## 常用开发命令

### 不同平台构建

#### Android
```bash
# 构建并运行 Android 应用
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug

# 构建 Android 核心模块
./gradlew :core:assembleDebug
./gradlew :core:assembleRelease
```

#### iOS
```bash
# 构建 iOS framework
cd iosApp
pod install --repo-update
# 然后通过 Android Studio 或 Xcode 运行
```

#### HarmonyOS
```bash
# 构建 OHOS 产物（仅 Mac）
./2.0_ohos_test_publish.sh
# 然后在 DevEco Studio 中打开 ohosApp
```

### 发布到本地 Maven
```bash
# 默认 Kotlin 2.0.21
./2.0.21_test_publish.sh

# 特定 Kotlin 版本
./1.3.10_test_publish.sh  # Kotlin 1.3.10（需要 JDK11）
./1.4.20_test_publish.sh  # Kotlin 1.4.20（需要 JDK11）
./1.5.31_test_publish.sh  # Kotlin 1.5.31
./1.6.21_test_publish.sh  # Kotlin 1.6.21
./1.7.20_test_publish.sh  # Kotlin 1.7.20
./1.8.21_test_publish.sh  # Kotlin 1.8.21
./1.9.22_test_publish.sh  # Kotlin 1.9.22
```

### 测试用静态服务器
```bash
# 运行本地静态服务器进行测试
npm run serve
# 或
npm run server
```

### Gradle 任务
```bash
# 列出所有可用任务
./gradlew tasks

# 构建所有模块
./gradlew build

# 清理构建
./gradlew clean

# 组装所有输出
./gradlew assemble

# 代码质量检查
./gradlew lint                # 运行 lint 检查
./gradlew lintDebug           # Lint 调试版本
./gradlew lintRelease         # Lint 发布版本
./gradlew lintFix             # 应用安全的 lint 修复
./gradlew check               # 运行所有检查
```

## 开发工作流

### 模块依赖
开发功能时：
1. 核心功能 → 修改 `core` 模块
2. UI 组件 → 修改 `compose` 模块 
3. 平台特定渲染 → 修改 `core-render-[platform]`
4. 示例/测试代码 → 修改 `demo` 模块

### KSP 代码生成
项目使用 KSP 进行注解处理。生成的代码位置：
- Android: `build/generated/ksp/android/[debug|release]/kotlin`
- iOS: `build/generated/ksp/ios/[target]/kotlin`
- JS: `build/generated/ksp/js/jsMain/kotlin`

### 环境要求
- JDK 17（Kotlin 2.0.21 默认）
- JDK 11（Kotlin 1.3.10/1.4.20）
- Android Studio 2024.2.1+（设置 Gradle JDK 为 17）
- Xcode 及 CocoaPods (iOS)
- DevEco Studio 5.1.0+ 及 API 18+ (HarmonyOS)

### 平台特定说明

**Android**：
- 最低 SDK: 21 (Android 5.0)
- 目标 SDK: 32
- 编译 SDK: 34

**iOS**：
- 最低 iOS: 12.0
- 在 Xcode Build Settings 中设置 `User Script Sandboxing` 为 `No`
- 构建前运行 `pod install --repo-update`

**HarmonyOS**：
- 需要 HarmonyOS Next 5.0.0(12)+
- 仅在 macOS 上构建
- 运行前在 DevEco Studio 中签名应用

### 测试
项目包含多种测试配置：
- 单元测试：运行 `./gradlew test`
- Android 仪器测试：`./gradlew connectedAndroidTest`
- iOS 测试：通过 Xcode 测试运行器

## 重要约定

### 包结构
- Kuikly 核心代码：`com.tencent.kuikly`
- Compose 代码：`com.tencent.kuikly.compose`（非 androidx.compose）
- Demo 代码：模块特定的包

### 版本管理
- 通过 `KUIKLY_KOTLIN_VERSION` 环境变量控制 Kotlin 版本
- 通过 `KUIKLY_AGP_VERSION` 环境变量控制 AGP 版本
- 不同 Kotlin 版本对应不同的 `settings.[version].gradle.kts` 文件

### 构建输出位置
- Android AAR: `core/build/outputs/aar/`
- iOS Framework: `build/cocoapods/framework/`
- JS Bundle: `build/js/packages/[module]/kotlin/`
- OHOS SO: 平台特定的构建目录