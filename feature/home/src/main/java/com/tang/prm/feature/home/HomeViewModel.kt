package com.tang.prm.feature.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Anniversary
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.TodoItem
import com.tang.prm.domain.model.HomeOrbitalMode
import com.tang.prm.domain.usecase.HomeAggregateData
import com.tang.prm.domain.usecase.HomeDataAggregationUseCase
import com.tang.prm.domain.usecase.HomeSettingsUseCase
import com.tang.prm.domain.usecase.HomeStats
import com.tang.prm.domain.usecase.HomeStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

// A-2 修复：拆分 HomeUiState 为 HomeDataState + HomeDialogState，与 feature/events、
// feature/reflect 模块的 UiState(data, dialog) 约定保持一致。
// 统计字段直接复用 domain 层 HomeStats，一次消除 13 个重复字段（giftCount/contactCount/...）。

/**
 * 首页数据态：承载所有需要在 UI 渲染的数据。
 *
 * 统计字段统一通过 [stats] 暴露，调用方用 `uiState.data.stats.giftCount` 等读取，
 * 与 [HomeStatDef.statProvider] 配合可直接从 stats 提取对应字段。
 */
data class HomeDataState(
    val greeting: String = "",
    val upcomingAnniversaries: List<Anniversary> = emptyList(),
    val recentEvents: List<Event> = emptyList(),
    val pendingTodos: List<TodoItem> = emptyList(),
    val stats: HomeStats = HomeStats(),
    val decorPhotoPath: String? = null,
    val homeOrbitalMode: HomeOrbitalMode = HomeOrbitalMode.ORBITAL,
    val isLoading: Boolean = true,
    // B-2/A-5 修复：combine 上游异常时承载错误状态，UI 据此渲染错误态与重试入口
    val error: Throwable? = null
)

/**
 * 首页弹窗态：承载瞬时 UI 提示。
 *
 * 当前只有 [transientError]（B-7 修复：写操作失败时触发 Snackbar）。
 * 未来加任何弹窗（确认对话框、编辑弹窗等）都往这里加字段，不污染 [HomeDataState]。
 */
data class HomeDialogState(
    val transientError: Throwable? = null
)

data class HomeUiState(
    val data: HomeDataState = HomeDataState(),
    val dialog: HomeDialogState = HomeDialogState()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeDataUseCase: HomeDataAggregationUseCase,
    private val homeStatsUseCase: HomeStatsUseCase,
    // A-1 修复：通过 HomeSettingsUseCase 访问 SettingsRepository，与项目其他模块约定一致
    private val homeSettingsUseCase: HomeSettingsUseCase
) : ViewModel() {

    // B-7 修复：写操作失败时把错误写入 transientError，UI 据此显示 Snackbar
    private val _transientError = MutableStateFlow<Throwable?>(null)

    // N-2 修复：retry trigger——每次 emit 都让 flatMapLatest 重新订阅上游 combine，
    // 真正重启数据加载，而非依赖 WhileSubscribed 自动重订阅（原注释错误，订阅未中断不会重试）。
    // extraBufferCapacity=1 + DROP_OLDEST 保证 tryEmit 永不丢失（即使无订阅者也能缓存最新一次）。
    private val _retryTrigger = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private fun launchWithErrorHandling(block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block() }.onFailure {
                Log.e(TAG, "操作失败", it)
                _transientError.value = it
            }
        }
    }

    /**
     * 问候语随时间更新（#8 修复）。
     *
     * 原实现固定 30 分钟轮询，跨 12:00/18:00 时段分界时最多延迟 30 分钟才更新问候语
     * （如 11:50 打开 App，12:20 才切换为"下午好"）。
     *
     * 现动态计算到下一时段分界（12 / 18 / 次日 0 点）的延迟，确保时段切换及时。
     */
    private val greetingFlow: Flow<String> = flow {
        while (true) {
            emit(calculateGreeting())
            delay(millisecondsUntilNextGreetingBoundary())
        }
    }

    /** 计算到下一 [Greeting] 时段分界的毫秒数 */
    private fun millisecondsUntilNextGreetingBoundary(): Long {
        val now = Calendar.getInstance()
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val nextHour = when (Greeting.forHour(currentHour)) {
            Greeting.MORNING -> 12
            Greeting.AFTERNOON -> 18
            Greeting.EVENING -> 0  // 次日 0 点
        }
        val nextCal = Calendar.getInstance().apply {
            timeInMillis = now.timeInMillis
            if (nextHour == 0) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
            set(Calendar.HOUR_OF_DAY, nextHour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (nextCal.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
    }

    // Q-13 修复：用 Greeting enum 替代硬编码 when 分支，单一来源、易测试、易 i18n
    private fun calculateGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return Greeting.forHour(hour).text
    }

    // N-2 修复：用 _retryTrigger + flatMapLatest 真正重启上游。
    // 原实现 .catch 后 flow 进入完成态，StateFlow 缓存错误态永不再发新值，
    // 即使 UI 重新订阅也无效——retry() 空函数导致错误态成为死胡同，用户必须杀进程。
    // 现每次 retry() 都触发 flatMapLatest 重新构建上游 combine，错误态可恢复。
    //
    // 关键点：.catch 必须放在 flatMapLatest 内部（捕获 combine 内部异常），
    // 而非外层。否则 .catch 发射 error 态后整条 flow 完成终止，_retryTrigger 后续
    // emit 将无人订阅，retry() 失效。内层 .catch 仅完成 flatMapLatest 当前内部 flow，
    // 外层（_retryTrigger → flatMapLatest → combine(_transientError) → stateIn）
    // 仍保持活跃，retry() emit Unit 后 flatMapLatest 会启动全新内部 flow。
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = _retryTrigger
        // 初始订阅时立即触发一次加载（emit Unit），无需 UI 显式调用 retry
        .onStart { emit(Unit) }
        .flatMapLatest {
            combine(
                greetingFlow,
                homeDataUseCase().distinctUntilChanged(),
                homeStatsUseCase().distinctUntilChanged(),
                homeSettingsUseCase.getDecorPhotoPath(),
                homeSettingsUseCase.getHomeOrbitalMode()
            ) { greeting, data: HomeAggregateData, stats: HomeStats, decorPhotoPath: String?, orbitalMode: HomeOrbitalMode ->
                // 第一阶段：组合 5 个数据源，输出基础 data state（不含瞬时错误）
                // D-1 修复：移除 userName flow 订阅，UI 从不读取
                // A-2 修复：统计字段直接复用 HomeStats，不再展开 13 个字段
                HomeUiState(
                    data = HomeDataState(
                        greeting = greeting,
                        recentEvents = data.recentEvents,
                        upcomingAnniversaries = data.upcomingAnniversaries,
                        pendingTodos = data.pendingTodos,
                        stats = stats,
                        isLoading = false,
                        decorPhotoPath = decorPhotoPath,
                        homeOrbitalMode = orbitalMode
                    )
                )
            }
            // B-2/A-5 修复：combine 上游异常不再让 uiState 进入失败终止态。
            // .catch 放在 flatMapLatest 内部：仅完成当前内部 flow，外层 _retryTrigger
            // 仍保持订阅活跃，retry() 可触发 flatMapLatest 启动全新内部 flow 恢复加载。
            .catch { th ->
                Log.e(TAG, "首页数据加载失败", th)
                emit(HomeUiState(data = HomeDataState(isLoading = false, error = th)))
            }
        }
        .combine(_transientError) { state, transientError ->
            // 第二阶段：合并瞬时错误到 dialog state，UI 据此显示 Snackbar
            state.copy(dialog = state.dialog.copy(transientError = transientError))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    /**
     * U-2/N-2 修复：UI 错误态点击重试，触发 [_retryTrigger] emit，
     * flatMapLatest 会取消当前上游订阅并重新构建 combine，真正重启数据加载。
     *
     * @return tryEmit 结果。true=已投递到缓冲或订阅者；false=缓冲满且无订阅者（实际不会发生，
     *   extraBufferCapacity=1 + DROP_OLDEST 保证永不丢失）。
     */
    fun retry(): Boolean = _retryTrigger.tryEmit(Unit)

    /** 清空瞬时错误（UI 显示 Snackbar 后调用） */
    fun consumeTransientError() {
        _transientError.value = null
    }

    // D-6/D-7 修复：删除 toggleTodoCompletion/completeReminder——UI 从不调用，仅测试调用
    // 同步移除 todoRepository/reminderRepository 依赖（A-1）

    fun setDecorPhotoPath(path: String?) {
        launchWithErrorHandling { homeSettingsUseCase.setDecorPhotoPath(path) }
    }

    private companion object {
        const val TAG = "HomeViewModel"
    }
}
