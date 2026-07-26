package com.tang.prm.data.repository

import com.tang.prm.data.local.dao.CustomTypeDao
import com.tang.prm.data.mapper.toDomain
import com.tang.prm.data.mapper.toEntity
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.repository.CustomTypeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.tang.prm.data.mapper.mapList
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomTypeRepositoryImpl @Inject constructor(
    private val customTypeDao: CustomTypeDao
) : CustomTypeRepository {

    /**
     * Q-9 修复：Domain 层使用 [CustomCategory] 枚举，DAO 层保持 String。
     * 边界转换：将枚举名作为 String 传给 DAO 查询。
     */
    override fun getTypesByCategory(category: CustomCategory): Flow<List<CustomType>> {
        return customTypeDao.getTypesByCategory(category.name).mapList { it.toDomain() }
    }

    override fun getAllTypes(): Flow<List<CustomType>> {
        return customTypeDao.getAllTypes().mapList { it.toDomain() }
    }

    /**
     * Q-9 修复：返回值键类型改为 [CustomCategory]。
     * 未知脏数据（DB 中的孤儿 category）会被 [CustomTypeEntity.toDomain] 兜底为 EVENT_TYPE，
     * 因此 Map 的键集合是确定的枚举值集合，调用方可安全用 exhaustive `when`。
     */
    override fun getAllTypesGroupedByCategory(): Flow<Map<CustomCategory, List<CustomType>>> =
        customTypeDao.getAllTypes()
            .mapList { it.toDomain() }
            .map { types -> types.groupBy { it.category } }

    override suspend fun insertType(type: CustomType): Long {
        return customTypeDao.insertType(type.toEntity())
    }

    override suspend fun insertTypes(types: List<CustomType>) {
        customTypeDao.insertTypes(types.map { it.toEntity() })
    }

    override suspend fun deleteTypeById(id: Long) {
        customTypeDao.deleteTypeById(id)
    }

    override suspend fun getTypeCountByCategory(category: CustomCategory): Int {
        return customTypeDao.getTypeCountByCategory(category.name)
    }
}
