package com.tang.prm.data.mapper

import com.tang.prm.data.local.entity.CustomTypeEntity
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType

/**
 * CustomType 域模型与 Entity 之间的映射。
 *
 * Q-9 修复：[CustomType.category] 在域层是 [CustomCategory] 枚举，
 * 在持久化层 [CustomTypeEntity.category] 是 String（DB 列类型）。
 * 边界转换在此完成，避免枚举穿透到 data 层。
 *
 * 兼容性：DB 历史数据与枚举名一致（如 "EVENT_TYPE" ↔ [CustomCategory.EVENT_TYPE]），
 * 未知脏数据通过 [CustomCategory.fromNameOrNull] 兜底为 EVENT_TYPE（保持降级路径）。
 */
fun CustomTypeEntity.toDomain(): CustomType = CustomType(
    id = id,
    category = CustomCategory.fromNameOrNull(category) ?: CustomCategory.EVENT_TYPE,
    name = name,
    key = key,
    color = color,
    icon = icon,
    sortOrder = sortOrder,
    isDefault = isDefault,
    createdAt = createdAt
)

fun CustomType.toEntity(): CustomTypeEntity = CustomTypeEntity(
    id = id,
    category = category.name,
    name = name,
    key = key,
    color = color,
    icon = icon,
    sortOrder = sortOrder,
    isDefault = isDefault,
    createdAt = createdAt
)
