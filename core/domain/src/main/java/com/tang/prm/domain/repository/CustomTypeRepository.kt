package com.tang.prm.domain.repository

import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import kotlinx.coroutines.flow.Flow

interface CustomTypeRepository {
    fun getTypesByCategory(category: CustomCategory): Flow<List<CustomType>>
    fun getAllTypes(): Flow<List<CustomType>>
    fun getAllTypesGroupedByCategory(): Flow<Map<CustomCategory, List<CustomType>>>
    suspend fun insertType(type: CustomType): Long
    suspend fun insertTypes(types: List<CustomType>)
    suspend fun deleteTypeById(id: Long)
    suspend fun getTypeCountByCategory(category: CustomCategory): Int
}
