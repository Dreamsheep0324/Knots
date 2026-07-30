plugins {
    id("tang.android.feature")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.tang.prm.feature.divination"

    // 让 Log.e/Log.w 等返回默认值（0），与 :feature:chat / :feature:people / :feature:recipes / :feature:home / :feature:events 一致。
    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:ui"))
    implementation(project(":engine:divination"))

    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.kotlinx.serialization.json)

    // Unit Test
    testImplementation(libs.bundles.test)

    // Android Test
    androidTestImplementation(libs.bundles.android.test)
    androidTestImplementation(platform(libs.compose.bom))
}

tasks.withType<Test> {
    useJUnitPlatform()
}
