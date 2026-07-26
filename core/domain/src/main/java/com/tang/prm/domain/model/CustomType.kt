package com.tang.prm.domain.model

/**
 * 用户自定义类型条目。
 *
 * @param category 所属分类，取值见 [CustomCategory]（如 [CustomCategory.EVENT_TYPE] / [CustomCategory.EMOTION]）
 * @param key 业务去重键（同 category 内唯一），用于程序比对；为空时以 [name] 为键
 * @param isDefault 是否为系统预置默认项（不可删除）
 */
data class CustomType(
    val id: Long = 0,
    val category: CustomCategory,
    val name: String,
    val key: String = "",
    val color: String? = null,
    val icon: String? = null,
    val sortOrder: Int = 0,
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Q-9 修复：CustomCategory 改为枚举类。
 *
 * 自定义类型分类的单一来源。所有取值用于 [CustomType.category] 字段，作为 custom_types 表的
 * 分组维度。新增分类时必须在此添加枚举值，编译期穷尽性检查可防止遗漏。
 *
 * **DB 兼容性**：数据库存储为 String（[CustomCategory.name]），由 [com.tang.prm.data.mapper.CustomTypeMapper]
 * 与 [com.tang.prm.data.repository.CustomTypeRepositoryImpl] 在边界做转换。
 * 现有 DB 数据无需迁移——枚举名与历史存储值完全一致。
 *
 * 调用方：ContactFormReferenceDataUseCase（关系/教育/爱好/习惯/饮食/技能）、
 * AddEventViewModel（事件类型/情绪/天气）、AddAnniversaryViewModel（纪念日类型）、
 * AddSubscriptionViewModel（订阅分类）、FootprintAggregationUseCase、
 * CleanCustomTypeUseCase、DeleteCustomTypeUseCase、ObserveEventsAggregateUseCase。
 *
 * `when (category)` 现在是 exhaustive：漏改分支会编译报错，消除 `else -> emptyList()` 兜底。
 *
 * @property displayName 用户可见的中文显示名（用于 UI 展示与日志可读性，不参与 DB 存储）
 */
enum class CustomCategory(val displayName: String) {
    /** 事件自定义类型（如"聚餐"/"见面"之外的扩展类型） */
    EVENT_TYPE("事件类型"),

    /** 事件情绪标签 */
    EMOTION("情绪"),

    /** 事件天气标签 */
    WEATHER("天气"),

    /** 联系人关系标签（如"同事"/"朋友"） */
    RELATIONSHIP("关系"),

    /** 人物关系类型（此人物与其他人物的关系，如"配偶"/"父母"/"大学同学"） */
    PERSON_RELATION("人物关系"),

    /** 纪念日自定义类型（如"生日"/"纪念日"之外的扩展类型） */
    ANNIVERSARY_TYPE("纪念日类型"),

    /** 联系人教育背景（如"本科"/"硕士"） */
    EDUCATION("教育背景"),

    /** 联系人爱好标签 */
    HOBBY("爱好"),

    /** 联系人习惯标签 */
    HABIT("习惯"),

    /** 联系人饮食偏好 */
    DIET("饮食偏好"),

    /** 联系人技能标签 */
    SKILL("技能"),

    /** 订阅自定义分类（如"娱乐"/"工具"） */
    SUBSCRIPTION_CATEGORY("订阅分类");

    companion object {
        /** 安全转换：DB 脏数据兜底，未知字符串返回 null（由调用方按需过滤） */
        fun fromNameOrNull(name: String?): CustomCategory? =
            entries.firstOrNull { it.name == name }
    }
}
