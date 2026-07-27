package com.tang.prm.ui.animation.primitives

import kotlinx.coroutines.delay
import kotlin.math.min

/**
 * 可暂停的 delay（#10 修复）。
 *
 * 当 [isResumed] 返回 false（如 App 切后台、界面不可见）时，内部循环会以 100ms 步进空转，
 * 不推进剩余时间；恢复 true 后才继续消耗剩余时间。
 *
 * 与裸 [delay] 的区别：裸 delay 在 App 切后台时仍会按物理时间推进，导致动画/轮询在后台
 * 继续消耗 CPU 与电量。本函数让"暂停"语义对调用方透明。
 *
 * 与 [rememberPausableInfiniteFloatLoop] 的区别：后者用于无限循环动画，本函数用于
 * 有限时长的延迟（如 60s 日期轮询、30min 问候语轮询、打字机淡入淡出）。
 *
 * @param ms 延迟总时长（毫秒）
 * @param isResumed 返回 false 时暂停计时，返回 true 时继续
 */
public suspend fun pausableDelay(ms: Long, isResumed: () -> Boolean) {
    val step = 50L
    var remaining = ms
    while (remaining > 0) {
        if (!isResumed()) {
            delay(100)
            continue
        }
        delay(min(step, remaining))
        remaining -= step
    }
}
