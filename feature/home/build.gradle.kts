plugins {
    id("tang.android.feature")
}

android {
    namespace = "com.tang.prm.feature.home"

    // 单元测试中 android.util.Log 默认会抛 RuntimeException("not mocked")，
    // 让 Log.e/Log.w 等返回默认值（0），与 :feature:people / :feature:recipes 一致。
    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:ui"))

    implementation(libs.coil.compose)
}

tasks.withType<Test> {
    useJUnitPlatform()
}
