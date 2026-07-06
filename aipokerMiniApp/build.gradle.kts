import java.nio.file.Paths

plugins {
    kotlin("multiplatform")
}

kotlin {
    js(IR) {
        browser {
            webpackTask {
                outputFileName = "aipokerMiniApp.js"
            }
            commonWebpackConfig {
                output?.library = null
                devtool = null
            }
        }
        binaries.executable()
    }

    sourceSets {
        val jsMain by getting {
            kotlin.srcDir("../miniApp/src/jsMain/kotlin")
            dependencies {
                implementation(project(":core-render-web:base"))
                implementation(project(":core-render-web:miniapp"))
            }
        }
    }
}

val businessModule = project(":aipoker")

fun copyBusinessBundle(buildType: String) {
    val sourceDir = businessModule.layout.buildDirectory
        .dir("kotlin-webpack/js/${buildType}Executable")
        .get()
        .asFile
    copy {
        from(sourceDir) {
            include("aipoker.js")
        }
        into(layout.buildDirectory.dir("../dist/business"))
    }
}

project.afterEvaluate {
    tasks.register<Copy>("syncMiniAppTemplate") {
        from("../miniApp/dist") {
            include(
                "base.wxml",
                "comp.js",
                "comp.json",
                "comp.wxml",
                "custom-wrapper.js",
                "custom-wrapper.json",
                "custom-wrapper.wxml",
                "utils.wxs",
            )
        }
        into("$projectDir/dist")
    }

    tasks.register<Copy>("syncRenderDevelopmentToDist") {
        dependsOn("syncMiniAppTemplate")
        from("$buildDir/kotlin-webpack/js/developmentExecutable")
        into("$projectDir/dist/lib")
        include("**/*.js", "**/*.d.ts")
    }

    tasks.register<Copy>("syncRenderProductionToDist") {
        dependsOn("syncMiniAppTemplate")
        from("$buildDir/kotlin-webpack/js/productionExecutable")
        into("$projectDir/dist/lib")
        include("**/*.js", "**/*.d.ts")
    }

    tasks.named("jsBrowserDevelopmentWebpack") {
        finalizedBy("syncRenderDevelopmentToDist")
    }
    tasks.named("jsBrowserProductionWebpack") {
        finalizedBy("syncRenderProductionToDist")
    }

    tasks.register("jsMiniAppDevelopmentWebpack") {
        group = "kuikly"
        dependsOn(
            "jsBrowserDevelopmentWebpack",
            ":aipoker:jsBrowserDevelopmentWebpack",
        )
        doLast { copyBusinessBundle("development") }
    }

    tasks.register("jsMiniAppProductionWebpack") {
        group = "kuikly"
        dependsOn(
            "jsBrowserProductionWebpack",
            ":aipoker:jsBrowserProductionWebpack",
        )
        doLast { copyBusinessBundle("production") }
    }
}
