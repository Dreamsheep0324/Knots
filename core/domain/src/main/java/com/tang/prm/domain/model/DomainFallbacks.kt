package com.tang.prm.domain.model

/**
 * 领域分组兜底键（ARCH-1 修复）——不是 UI 文案。
 *
 * 「未分类」/「未知人物」分别用作订阅分组与礼物联系人名的兜底**键**：
 * domain 统计（SubscriptionStatsUseCase/ObserveGiftListUseCase）与 UI 层
 * （SubscriptionsViewModel 等）做相同兜底时必须引用本常量，保证两侧产出同一分组键。
 *
 * 原 AppStrings 整体已迁 core:ui（UI 文案归属）；这两条因是分组键留在 domain。
 */
object DomainFallbacks {
    const val UNCATEGORIZED_CATEGORY = "未分类"
    const val UNKNOWN_CONTACT = "未知人物"
}
