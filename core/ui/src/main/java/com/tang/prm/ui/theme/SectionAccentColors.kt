package com.tang.prm.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 表单分区与详情页 Tab 的强调色集中定义。
 *
 * 这些颜色在浅色与深色模式下通用（图标 tint、淡色背景由调用方做 alpha 调整）。
 *
 * 设计原则：
 * - 同一概念在不同界面复用同一色值（如基本信息 = 档案 = 浅蓝），消除重复硬编码
 * - 新增分区色应优先复用现有色值；确实需要新色时在此集中声明
 * - 调用方通过语义化名称引用，禁止在 UI 层散布 `Color(0xFF...)` 字面量
 */
object SectionAccentColors {
    /** 浅蓝：基本信息 / 档案 */
    val basicInfo: Color = Color(0xFF42A5F5)

    /** 深橙：关系标签 */
    val relationship: Color = Color(0xFFE65100)

    /** 青绿：人物关系 */
    val personRelation: Color = Color(0xFF0F766E)

    /** 浅绿：重要日期 / 事件 */
    val importantDates: Color = Color(0xFF66BB6A)

    /** 青蓝：联系方式 */
    val contactInfo: Color = Color(0xFF4DD0E1)

    /** 浅紫：位置信息 / 对话 */
    val location: Color = Color(0xFF9575CD)

    /** 玫瑰红：个人特征 / 纪念日 */
    val personalFeatures: Color = Color(0xFFF43F5E)

    /** 中灰：简介 / 备注 */
    val notes: Color = Color(0xFF64748B)

    /** 暖黄：心绪 */
    val thoughts: Color = Color(0xFFEAB308)

    /** 主橙：亲密度 / 礼物（与 [SceneOrange] 一致） */
    val intimacy: Color = SceneOrange
}
