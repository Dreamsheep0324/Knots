package com.tang.prm.domain.usecase

import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.FootprintItem
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.CustomTypeRepository
import com.tang.prm.domain.repository.EventRepository
import com.tang.prm.domain.util.TimeZones
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.Instant
import javax.inject.Inject

/**
 * 足迹统计信息（由 UseCase 预聚合，ViewModel 不再感知分隔符与时区）。
 */
data class FootprintStats(
    val totalCityCount: Int = 0,
    val availableYears: List<Int> = emptyList(),
    val totalFootprintsByYear: Map<Int, Int> = emptyMap()
)

/**
 * 足迹数据聚合结果
 */
data class FootprintAggregateData(
    val footprints: List<FootprintItem>,
    val contacts: List<Contact>,
    val eventTypes: List<CustomType>,
    val stats: FootprintStats = FootprintStats()
)

/**
 * 足迹数据聚合 UseCase
 *
 * 将 FootprintsViewModel 中的多 Repository 数据聚合逻辑提取到此 UseCase，
 * 同时承担城市统计与年份归类的业务/时区计算，避免逻辑泄漏到 ViewModel。
 */
class FootprintAggregationUseCase @Inject constructor(
    private val eventRepository: EventRepository,
    private val contactRepository: ContactRepository,
    private val customTypeRepository: CustomTypeRepository
) {
    operator fun invoke(): Flow<FootprintAggregateData> = combine(
        eventRepository.getEventsWithLocation().distinctUntilChanged(),
        contactRepository.getAllContacts().distinctUntilChanged(),
        customTypeRepository.getTypesByCategory(CustomCategory.EVENT_TYPE).distinctUntilChanged()
    ) { events, contacts, eventTypes ->
        val footprints = events
            .filter { !it.location.isNullOrBlank() }
            .map { event ->
                val participant = event.representativeParticipant
                FootprintItem(
                    id = event.id,
                    location = event.location ?: "",
                    date = event.time,
                    eventType = event.customTypeName ?: event.type.name,
                    eventTitle = event.title,
                    contactId = participant?.id,
                    contactName = participant?.name,
                    contactAvatar = participant?.avatar,
                    description = event.description,
                    weather = event.weather,
                    emotion = event.emotion,
                    photoCount = event.photosCount,
                    allContactIds = event.participants.map { it.id }
                )
            }
            .sortedByDescending { it.date }

        val stats = computeStats(footprints)
        FootprintAggregateData(footprints, contacts, eventTypes, stats)
    }

    private fun computeStats(footprints: List<FootprintItem>): FootprintStats {
        val totalCityCount = footprints
            .mapNotNull { it.location.split("·").firstOrNull() }
            .distinct()
            .size

        // BUG-1 修复：年份归类统一北京时区——原 systemDefault 与 FilterExt 年份过滤（P-4）
        // 的时区不一致，非北京时区设备上"年份条计数"与"过滤后列表"永不吻合
        val byYear = footprints.groupBy {
            Instant.ofEpochMilli(it.date).atZone(TimeZones.BEIJING).year
        }

        return FootprintStats(
            totalCityCount = totalCityCount,
            availableYears = byYear.keys.sortedDescending(),
            totalFootprintsByYear = byYear.mapValues { it.value.size }
        )
    }
}
