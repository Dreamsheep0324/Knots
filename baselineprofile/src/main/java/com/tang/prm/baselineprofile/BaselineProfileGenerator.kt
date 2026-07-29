package com.tang.prm.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.By
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Baseline Profile 生成器
 *
 * 覆盖应用冷启动 + 关键用户旅程（Tab 切换、列表滚动），生成 AOT 编译配置以优化运行时性能。
 *
 * 稳定性策略：
 * - 使用 `By.desc()` 选择器（contentDescription）而非 `By.text()`，避免文案变更导致 flaky
 * - `findObject` 返回 null 时使用安全调用操作符跳过，确保单次交互失败不阻塞 Profile 生成
 * - 逐步扩展交互：当前覆盖 Tab 切换 + 滚动，后续可按需增加详情页跳转等旅程
 *
 * 运行方式：
 *   ./gradlew :baselineprofile:connectedBenchmarkAndroidTest \
 *     -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=BaselineProfile
 *
 * 生成完成后，baseline-prof.txt 会自动写入 app/src/main/baseline-prof.txt
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generateBaselineProfile() {
        baselineProfileRule.collect(
            packageName = PACKAGE_NAME,
            includeInStartupProfile = true
        ) {
            // 冷启动并等待首帧绘制完成
            startActivityAndWait()
            // 等待 UI 完全稳定
            device.waitForIdle()

            // 旅程 1：Tab 切换（首页 → 事件 → 人物 → 纪念 → 首页）
            // 使用 contentDescription 选择器（GlassBottomBar/GlassSideBar 已设置 contentDescription = item.title）
            device.findObject(By.desc("事件"))?.click()
            device.waitForIdle()
            device.findObject(By.desc("人物"))?.click()
            device.waitForIdle()
            device.findObject(By.desc("纪念"))?.click()
            device.waitForIdle()
            device.findObject(By.desc("首页"))?.click()
            device.waitForIdle()

            // 旅程 2：列表滚动（首页频道区域）
            device.findObject(By.scrollable(true))?.scrollForward()
            device.waitForIdle()
        }
    }

    companion object {
        // 注意：:baselineprofile 模块无法直接引用 :app 的 BuildConfig.APPLICATION_ID，
        // 需与 app/build.gradle.kts 的 applicationId 保持同步。若包名变更，此处务必同步修改。
        private const val PACKAGE_NAME = "com.tang.prm"
    }
}
