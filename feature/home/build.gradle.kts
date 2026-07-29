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

    // androidTest（D-2：HomeScreenTest 从 :app 迁移至 :feature:home）
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.test.ext.junit)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.truth)
    androidTestImplementation(libs.mockk.android)
    androidTestImplementation(libs.navigation.compose)
}

tasks.withType<Test> {
    useJUnitPlatform()
}
