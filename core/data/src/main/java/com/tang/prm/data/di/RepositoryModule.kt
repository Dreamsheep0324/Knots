package com.tang.prm.data.di

import com.tang.prm.data.repository.*
import com.tang.prm.domain.divination.repository.DivinationRepository
import com.tang.prm.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindContactRepository(impl: ContactRepositoryImpl): ContactRepository

    @Binds
    @Singleton
    abstract fun bindContactGroupRepository(impl: ContactGroupRepositoryImpl): ContactGroupRepository

    @Binds
    @Singleton
    abstract fun bindContactTagRepository(impl: ContactTagRepositoryImpl): ContactTagRepository

    @Binds
    @Singleton
    abstract fun bindEventRepository(impl: EventRepositoryImpl): EventRepository

    // R-2 修复：EventStatsRepository 是 EventRepository 的父接口，分别绑定到同一实现，
    // 让 HomeStatsUseCase 只依赖统计职责（ISP），Hilt 自动解析到同一个 EventRepositoryImpl 单例。
    @Binds
    @Singleton
    abstract fun bindEventStatsRepository(impl: EventRepositoryImpl): EventStatsRepository

    @Binds
    @Singleton
    abstract fun bindAnniversaryRepository(impl: AnniversaryRepositoryImpl): AnniversaryRepository

    @Binds
    @Singleton
    abstract fun bindTodoRepository(impl: TodoRepositoryImpl): TodoRepository

    @Binds
    @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindCustomTypeRepository(impl: CustomTypeRepositoryImpl): CustomTypeRepository

    @Binds
    @Singleton
    abstract fun bindGiftRepository(impl: GiftRepositoryImpl): GiftRepository

    @Binds
    @Singleton
    abstract fun bindThoughtRepository(impl: ThoughtRepositoryImpl): ThoughtRepository

    @Binds
    @Singleton
    abstract fun bindCircleRepository(impl: CircleRepositoryImpl): CircleRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(impl: FavoriteRepositoryImpl): FavoriteRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    // R-1 修复：UiPreferencesSettings 是 SettingsRepository 的父接口，分别绑定到同一实现，
    // 让 HomeSettingsUseCase 只依赖 UI 偏好职责（ISP），Hilt 自动解析到同一个 SettingsRepositoryImpl 单例。
    @Binds
    @Singleton
    abstract fun bindUiPreferencesSettings(impl: SettingsRepositoryImpl): UiPreferencesSettings

    // R-1 ISP：联系人拖拽排序偏好子接口，ContactsViewModel 只依赖排序职责。
    @Binds
    @Singleton
    abstract fun bindContactOrderSettings(impl: SettingsRepositoryImpl): ContactOrderSettings

    // R-1 ISP：皮肤旋钮通用 KV 子接口，皮肤框架消费（TangTheme 装配链）。
    @Binds
    @Singleton
    abstract fun bindSkinSettingsRepository(impl: SettingsRepositoryImpl): SkinSettingsRepository

    @Binds
    @Singleton
    abstract fun bindDivinationRepository(impl: DivinationRepositoryImpl): DivinationRepository

    @Binds
    @Singleton
    abstract fun bindAiRepository(impl: AiRepositoryImpl): AiRepository

    @Binds
    @Singleton
    abstract fun bindBackupRepository(impl: BackupRepositoryImpl): BackupRepositoryInterface

    // A-9 修复：BackupRepositoryInterface 拆分为 3 个子接口，分别绑定到同一实现，
    // 让调用方按需依赖子接口（ISP），Hilt 自动解析到同一个 BackupRepositoryImpl 单例。
    @Binds
    @Singleton
    abstract fun bindImageOrphanCleaner(impl: BackupRepositoryImpl): ImageOrphanCleaner

    @Binds
    @Singleton
    abstract fun bindBackupDirectoryManager(impl: BackupRepositoryImpl): BackupDirectoryManager

    @Binds
    @Singleton
    abstract fun bindBackupRepositoryTyped(impl: BackupRepositoryImpl): BackupRepository

    @Binds
    @Singleton
    abstract fun bindAppRestarter(impl: AppRestarterImpl): AppRestarter

    @Binds
    @Singleton
    abstract fun bindSubscriptionRepository(impl: SubscriptionRepositoryImpl): SubscriptionRepository

    @Binds
    @Singleton
    abstract fun bindWebDavRepository(impl: WebDavRepositoryImpl): WebDavRepository

    @Binds
    @Singleton
    abstract fun bindUpdateRepository(impl: UpdateRepositoryImpl): UpdateRepository

    @Binds
    @Singleton
    abstract fun bindRecipeRepository(impl: RecipeRepositoryImpl): RecipeRepository

    // R-3 修复：RecipeTagRepository 从 RecipeRepository 拆分，Tag 作为独立聚合根（ISP）。
    @Binds
    @Singleton
    abstract fun bindRecipeTagRepository(impl: RecipeTagRepositoryImpl): RecipeTagRepository

    @Binds
    @Singleton
    abstract fun bindContactRelationRepository(impl: ContactRelationRepositoryImpl): ContactRelationRepository

    @Binds
    @Singleton
    abstract fun bindPersonRelationRepository(impl: PersonRelationRepositoryImpl): PersonRelationRepository

    // A-2 修复：EncryptionStatusProvider 绑定（替代原 domain 层全局可变单例）
    @Binds
    @Singleton
    abstract fun bindEncryptionStatusProvider(impl: EncryptionStatusProviderImpl): EncryptionStatusProvider
}
