plugins {
    id("tang.android.feature")
}

android {
    namespace = "com.tang.prm.feature.events"

    // 让 Log.e/Log.w 等返回默认值（0），与 :feature:chat / :feature:people / :feature:recipes / :feature:home 一致。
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

tasks.withType<Test> { useJUnitPlatform() }
