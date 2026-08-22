package com.tang.prm.domain.util

import java.time.ZoneId

/**
 * 项目时区单一真相源（SSOT-1 修复）。
 *
 * 硬约束：所有面向用户的日期计算统一北京时区（决策依据见 DateCalcUtils T-5、
 * ZodiacUtils B-4、FilterExt P-4 三轮修复——systemDefault 在跨时区设备/CI 上
 * 导致生日跨日、年份归类等边界漂移）。新增任何日期归组/边界判断必须引用本常量，
 * 禁止再写 `ZoneId.of("Asia/Shanghai")` 或 `systemDefault`。
 *
 * 例外：`Subscription.timezone` 是用户可配置的持久化字段（String），
 * 其默认值常量 [com.tang.prm.domain.model.DEFAULT_SUBSCRIPTION_TIMEZONE] 与本常量
 * 取值一致，二者 KDoc 互相指向。
 */
object TimeZones {
    val BEIJING: ZoneId = ZoneId.of("Asia/Shanghai")
}
