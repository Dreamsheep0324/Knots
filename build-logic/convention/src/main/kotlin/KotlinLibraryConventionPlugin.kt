import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.JavaVersion
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/**
 * 纯 JVM 模块通用配置（BUILD-1 修复）：Kotlin JVM + Java 17 + detekt + JUnit5 测试骨架。
 *
 * 适用于 core:domain / engine:divination——两者原先手写逐字重复的构建配置，
 * 且是全项目唯二没有 detekt 门禁的模块（逻辑最密集处反而无静态检查）。
 * detekt 三件套与 [AndroidLibraryConventionPlugin] 完全一致（含 buildUponDefaultConfig/parallel），
 * 首次接入的存量问题经 detektBaseline 生成基线，新增问题阻断。
 *
 * serialization 由模块按需自加（alias(libs.plugins.kotlin.serialization)），保持插件最小职责。
 */
class KotlinLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlin.jvm")
                apply("io.gitlab.arturbosch.detekt")
            }

            extensions.configure<JavaPluginExtension> {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }

            extensions.configure<KotlinJvmProjectExtension> {
                compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
            }

            extensions.configure<DetektExtension> {
                buildUponDefaultConfig = true
                parallel = true
                ignoreFailures = false
                config.setFrom(rootProject.files("config/detekt/detekt.yml"))
                baseline = file("detekt-baseline.xml")
            }

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
            dependencies {
                add("testImplementation", libs.findLibrary("junit-jupiter-api").get())
                add("testImplementation", libs.findLibrary("junit-jupiter-params").get())
                add("testRuntimeOnly", libs.findLibrary("junit-jupiter-engine").get())
                add("testImplementation", libs.findLibrary("truth").get())
            }
            tasks.withType<Test>().configureEach { useJUnitPlatform() }
        }
    }
}
