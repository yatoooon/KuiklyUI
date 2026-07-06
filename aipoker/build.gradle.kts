import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    kotlin("multiplatform")
    kotlin("native.cocoapods")
    id("com.android.library")
    id("com.google.devtools.ksp")
    id("com.tencent.kuikly-open.kuikly")
}

group = "com.aipoker"
version = "1.0.0"

repositories {
    google()
    mavenCentral()
    mavenLocal()
}

kotlin {
    androidTarget {
        publishLibraryVariantsGroupedByFlavor = true
        publishLibraryVariants("release")
    }

    js(IR) {
        moduleName = "aipoker"
        browser {
            webpackTask {
                outputFileName = "aipoker.js"
            }
            commonWebpackConfig {
                output?.library = null
                devtool = "source-map"
            }
        }
        binaries.executable()
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(project(":core"))
                implementation(project(":core-annotations"))
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }

    targets.withType<KotlinNativeTarget> {
        binaries.all {
            freeCompilerArgs += listOf(
                "-Xallocator=std",
                "-Xbinary=bundleId=com.aipoker.shared",
            )
        }
    }

    cocoapods {
        summary = "AIPoker shared Kuikly application"
        homepage = "https://aipoker.local"
        ios.deploymentTarget = "14.1"
        framework {
            isStatic = true
            baseName = "AIPokerShared"
        }
        license = "Proprietary"
        extraSpecAttributes["resources"] = "['src/commonMain/assets/**']"
    }
}

ksp {
    arg("pageName", project.properties["pageName"] as? String ?: "")
    arg("pageNameList", project.properties["pageNameList"] as? String ?: "")
    arg(Output.KEY_PACK_LOCAL_JS_BUNDLE, packLocalJsBundle())
}

dependencies {
    compileOnly(project(":core-ksp")) {
        add("kspIosArm64", this)
        add("kspIosX64", this)
        add("kspIosSimulatorArm64", this)
        add("kspAndroid", this)
        add("kspJs", this)
    }
}

android {
    compileSdk = 34
    namespace = "com.aipoker.shared"
    sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")

    defaultConfig {
        minSdk = 24
        targetSdk = 34
    }
}

fun packLocalJsBundle(): String {
    return project.properties[Output.KEY_PACK_LOCAL_JS_BUNDLE] as? String ?: ""
}

kuikly {
    js {
        outputName("aipoker")
    }
}
