plugins {
    id("tang.android.library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.tang.prm.data"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    testOptions {
        unitTests {
            // 本地单测中 android.util.Log 等框架调用返回默认值（与 7 个 feature 模块同款惯例）
            isReturnDefaultValues = true
        }
    }

    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

// JUnit5 测试引擎接线（与其他 15 个模块一致——遗漏此配置时 JUnit5 测试静默不执行，
// 仅 JUnit4 风格测试运行；曾致本模块 31 个 Jupiter 测试文件长期未真正跑过）
tasks.withType<Test> {
    useJUnitPlatform()
}

dependencies {
    implementation(project(":core:domain"))

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // kotlinx-serialization
    implementation(libs.kotlinx.serialization.json)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // DataStore + security
    implementation(libs.datastore.preferences)
    implementation(libs.security.crypto)

    // OkHTTP
    implementation(libs.okhttp)

    // Core
    implementation(libs.core.ktx)

    // Coroutines
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.json)
    // kxml2 用于 DavXmlParser 的 PROPFIND XML 解析。
    // implementation：打包进 APK，不依赖 Android 系统内置的 KXmlParser
    // （Android 14+ 部分设备如 MEIZU 21 已不暴露 org.kxml2.io.KXmlParser，
    // 导致 NoClassDefFoundError 闪退）。同时供单元测试使用。
    implementation("net.sf.kxml:kxml2:2.3.0")
    androidTestImplementation(libs.room.testing)
}
