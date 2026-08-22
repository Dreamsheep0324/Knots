package com.tang.prm.ui.strings

/**
 * 全局 UI 文案常量。
 *
 * ARCH-1 修复：自 core:domain 整体迁入——domain 是依赖图底座，任何模块改文案都会
 * 触发全量下游重编译；且领域层不应持有 feature 专属文案。原 Q-6 + D-7 + C-7 治理
 * （EventType 子对象与 enum displayName 重复删除）随迁保留。
 *
 * 注意：原 `Subscription.Common.UNCATEGORIZED` 与 `Gift.Common.UNKNOWN_CONTACT`
 * 是**领域分组键**而非 UI 文案，已留在 core:domain 的
 * [com.tang.prm.domain.model.DomainFallbacks]——UI 做相同兜底时引用它，
 * 保证 domain 统计与 UI 列表产出同一分组键。
 */
object AppStrings {

    /**
     * :app 模块全局 UI 文案常量（更新对话框、通知默认文案等）。
     */
    object App {
        object UpdateDialog {
            const val TITLE = "发现新版本"
            const val MESSAGE_TEMPLATE = "结绳 v%s 已发布，是否前往下载更新？"
            const val CONFIRM = "立即更新"
            const val DISMISS = "稍后再说"
        }

        object ReminderNotification {
            const val DEFAULT_TITLE = "提醒"
            const val DEFAULT_CONTENT = "您有一条新提醒"
        }
    }

    object Tabs {
        const val ALL = "全部"
        const val UPCOMING = "即将到来"
        const val PAST = "已过期"
    }

    object ContactDetail {
        const val PROFILE = "资料"
        const val EVENTS = "事件"
        const val ANNIVERSARY = "纪念"
        const val GIFTS = "礼物"
        const val THOUGHTS = "想法"
        const val CHATS = "对话"
    }

    /**
     * 反思模块（:feature:reflect）UI 文案常量。
     *
     * 终端风格装饰性文本（如 `"$ "`、`"ADD: "`、`"↳ "` 等纯符号）不迁移，
     * 仅收录用户可见的功能性文案。
     */
    object Reflect {
        object Common {
            const val CANCEL = "取消"
            const val DELETE = "删除"
            const val EDIT = "编辑"
            const val DONE = "完成"
            const val CLEAR = "清除"
            const val ALL = "全部"
            const val REMOVE = "移除"
        }

        object Album {
            const val TITLE = "往来相册"
            const val EMPTY_TITLE = "还没有照片"
            const val EMPTY_DESC = "在事件、对话或礼物中添加照片后会自动显示在这里"
            const val EMPTY_FILTERED = "没有符合条件的照片"
            const val FAVORITE_TOGGLE_FAILED = "收藏切换失败"
        }

        object Thoughts {
            const val ADD_TITLE = "新想法"
            const val EDIT_TITLE = "编辑想法"
            const val ADD_BUTTON = "添加"
            const val SAVE_BUTTON = "保存"
            const val PLACEHOLDER = "写下你的想法..."
            const val TYPE_LABEL = "类型"
            const val CONTACT_LABEL = "关联人物"
            const val CONTACT_LINKED = "关联"
            const val CONTACT_PICK = "选择人物"
            const val PRIVATE = "私密"
            const val PUBLIC = "公开"
            const val TODO = "待办"
            const val NOT_TODO = "非待办"
            const val DUE_DATE_PREFIX = "截止"
            const val DUE_DATE_SET = "设置截止日期"
            const val DELETE_TITLE = "删除想法"
            const val DELETE_CONFIRM = "确定要删除这个想法吗？此操作不可恢复。"
            const val SAVE_FAILED = "保存失败，请重试"
            const val DELETE_FAILED = "删除失败"
            const val TODO_TOGGLE_FAILED = "状态更新失败"
            const val FAVORITE_TOGGLE_FAILED = "收藏切换失败"
        }

        object Favorites {
            const val TITLE = "收藏夹"
            const val HEADER_TYPE = "类型"
            const val HEADER_NAME = "名称"
            const val HEADER_DATE = "日期"
        }
    }

    /**
     * 纪念模块（:feature:remember）UI 文案常量。
     *
     * Q-1 修复：原 7 个 .kt 文件中约 60 处中文字面量统一迁移至此。
     * `AppStrings.Tabs.ALL/UPCOMING/PAST` 为跨模块共享 Tab 文案，纪念模块直接复用。
     * `AnniversaryType.displayName`（生日/纪念日/节日）已由 enum 集中管理，不再迁移。
     */
    object Remember {
        object Screen {
            const val TITLE = "纪念"
            const val SEARCH_PLACEHOLDER = "搜索人物、昵称、纪念日"
            const val ADD_ANNIVERSARY = "新建纪念日"
            const val EDIT_ANNIVERSARY = "编辑纪念日"
            const val ADD_TABLET = "新建纪念"
        }

        object Empty {
            const val TITLE = "暂无纪念日"
            const val HINT = "记录重要的纪念日"
        }

        object Form {
            const val NAME_LABEL = "纪念日名称 *"
            const val NAME_PLACEHOLDER = "如：张三的生日"
            const val TYPE_SECTION_LABEL = "纪念日类型"
            const val CONTACT_LABEL = "关联联系人"
            const val CONTACT_PLACEHOLDER = "点击选择联系人（可选）"
            const val CONTACT_PICK_HINT = "选择"
            const val DATE_LABEL = "日期"
            const val DATE_PICK_HINT = "选择日期"
            const val REPEAT_LABEL = "每年重复"
            const val REMARKS_LABEL = "备注"
            const val REMARKS_PLACEHOLDER = "添加备注信息..."
            const val ICON_PICKER_TITLE = "选择图标"
            const val ICON_PICKER_CLOSE = "关闭"
            const val CHANGE_ICON_HINT = "点击更换图标"
            const val TYPE_DESC_BIRTHDAY = "记录生日，自动倒数"
            const val TYPE_DESC_ANNIVERSARY = "恋爱、结婚等重要日子"
            const val TYPE_DESC_HOLIDAY = "传统节日、公共假期"
        }

        object Detail {
            const val DATE_LABEL = "纪念日期"
            const val REPEAT_LABEL = "重复设置"
            const val REPEAT_VALUE = "每年重复"
            const val REMARKS_LABEL = "备注"
            const val DAYS_PASSED = "已过"
            const val COUNTDOWN = "倒数"
            const val DAY_UNIT = "天"
            const val CONTACT_LABEL = "关联人物"
            const val BACK = "返回"
            const val EDIT = "编辑"
            const val DELETE = "删除"
        }

        object Dialog {
            const val DELETE_TITLE = "确认删除"
            const val DELETE_MESSAGE = "确定要删除这个纪念日吗？删除后无法恢复。"
            const val DISCARD_TITLE = "放弃修改"
        }

        object Tablet {
            const val NEXT_BADGE = "即将到来 · NEXT"
            const val COUNTDOWN_LABEL = "COUNTDOWN"
            const val EMPTY_HERO_TITLE = "暂无即将到来的纪念"
            const val EMPTY_HERO_HINT = "点击右上角新建一个纪念日"
            const val TIMELINE_TITLE = "全年时间轴"
            const val TIMELINE_EN = "YEAR TIMELINE"
            const val TIMELINE_COUNT = "12 个月"
            const val BY_TYPE_TITLE = "按类型分组"
            const val BY_TYPE_EN = "BY TYPE"
            const val NO_EVENT = "无纪念"
            const val TODAY = "就是今天"
            const val UPCOMING_SUFFIX = "后到来"
            const val TODAY_BADGE = "今天"
            const val REPEAT_EVERY_YEAR = "每年"
            const val REPEAT_ONCE = "单次"
            const val MONTH_SUFFIX = "月"
            const val DAY_SUFFIX = "日"
            const val STATS_TEMPLATE = "共 %d 个 · %d 个即将到来 · %d 个已过"
            const val SEARCH_PLACEHOLDER = "搜索人物、纪念日..."
            const val COUNT_FORMAT_PLURAL = "%d 个"
            const val MORE_TEMPLATE = "+ %d 个"
            const val EMPTY_TYPE_TEMPLATE = "暂无%s"
            const val PAST_DAYS_TEMPLATE = "已过%d天"
            const val DAYS_TEMPLATE = "%d天"
            const val DATE_TEMPLATE = "%d月%d日"
            const val DATE_WITH_REPEAT_TEMPLATE = "%d月%d日 · 每年"
            const val MONTH_LABEL_TEMPLATE = "%d月"
            const val DAY_LABEL_TEMPLATE = "%d日"
        }

        object Card {
            const val TODAY_BADGE = "🎉 今天"
            const val COUNTDOWN = "倒数"
            const val DAYS_PASSED = "已过"
            const val DAY_UNIT = "天"
        }
    }

    /**
     * 圈子模块（:feature:circle）UI 文案常量。
     *
     * 终端风格装饰性符号（如 `> `、`[ ]`、`SYS_STAT` 等）不迁移，
     * 仅收录用户可见的功能性中文文案。
     */
    object Circle {
        object Screen {
            const val TITLE = "圈子系统"
            const val BACK = "返回"
            const val SEARCH = "搜索"
            const val CREATE = "新建圈子"
            const val EMPTY_TITLE = "还没有联系人"
            const val EMPTY_ACTION = "添加"
        }

        object Search {
            const val PLACEHOLDER = "搜索圈子或成员..."
            const val CONTACT_PLACEHOLDER = "搜索联系人..."
        }

        object Dialog {
            const val CREATE_TITLE = "> 新建圈子"
            const val EDIT_TITLE = "> 编辑圈子"
            const val ADD_MEMBER_TITLE = "> 添加成员"
            const val DELETE_TITLE = "> 确认删除?"
            const val DELETE_DESC = "此操作不可撤销。"
            const val NAME = "名称"
            const val DESCRIPTION = "描述"
            const val WAVEFORM = "波形"
            const val CANCEL = "取消"
            const val CREATE = "创建"
            const val SAVE = "保存"
            const val CONFIRM = "确认"
            const val EMPTY = "[暂无数据]"
            const val EMPTY_DIR = "[空目录]"
        }

        object Stats {
            const val TOTAL_CONTACTS = "总联系人"
            const val AVG_INTIMACY = "平均亲密度"
            const val CIRCLE_COUNT = "圈子数量"
            const val HIGH_INTIMACY = "高亲密度"
        }

        object Card {
            const val ONLINE = "在线"
            const val INTIMACY = "亲密度"
            const val RELATION = "关系"
            const val NOTES = "备注"
            const val UNKNOWN = "未知"
            const val NO_NOTES = "暂无备注信息"
            const val VIEW_PROFILE = "查看档案"
            const val REMOVE = "移除"
            const val ADD = "添加"
            const val EDIT = "编辑"
            const val DELETE = "删除"
            const val NO_RECORD = "无记录"
            const val TODAY = "今天"
            const val YESTERDAY = "昨天"
            const val DAYS_AGO = "天前"
            const val MONTHS_AGO = "个月前"
            const val YEARS_AGO = "年前"
            const val RECENT_LABEL = "最近"
            const val RELATION_LABEL = "关系"
            const val WAVEFORM_MONITOR_LABEL = "[实时波形监控]"
            const val CHARACTERS_UNIT = "字"
        }

        object Common {
            const val LOADING = "加载中"
        }

        object Waveform {
            const val DEFAULT_LABEL = "正弦波"
        }
    }

    /**
     * 订阅模块（:feature:subscription）UI 文案常量。
     *
     * Q-4 修复：原 6 个 .kt 文件中约 60 处中文字面量统一迁移至此。
     * `SubscriptionCycle.displayName`（每周/每月/每季/每年/一次性）已由 enum 集中管理，不再迁移。
     * 分组兜底键「未分类」见 [com.tang.prm.domain.model.DomainFallbacks.UNCATEGORIZED_CATEGORY]。
     */
    object Subscription {
        object Screen {
            const val TITLE = "订阅"
            const val BACK = "返回"
            const val ADD = "添加"
            const val SEARCH_PLACEHOLDER = "搜索订阅..."
            const val EMPTY_TITLE = "暂无订阅"
            const val EMPTY_HINT = "添加你的第一个订阅服务"
        }

        object Summary {
            const val TITLE = "费用概览"
            const val VIEW_STATS = "查看统计 ›"
            const val MONTHLY_EXPENSE = "月度支出"
            const val YEARLY_EXPENSE = "年度支出"
            const val EXPIRING_SOON = "即将到期"
            const val ACTIVE = "活跃订阅"
        }

        object Tabs {
            const val ALL = "全部"
            const val ACTIVE = "活跃"
            const val CANCELLED = "已取消"
            const val EXPIRED = "已过期"
        }

        object Badge {
            const val EXPIRED = "已过期"
            const val CANCELLED = "已取消"
            const val DAYS_TEMPLATE = "%d天"
        }

        object Form {
            const val EDIT_TITLE = "编辑订阅"
            const val ADD_TITLE = "新建订阅"
            const val NAME_LABEL = "名称"
            const val NAME_PLACEHOLDER = "订阅名称"
            const val CATEGORY_LABEL = "分类"
            const val CATEGORY_EMPTY = "暂无分类，点击新增"
            const val PRICE_SECTION = "价格与周期"
            const val PRICE_PLACEHOLDER = "金额"
            const val DATE_SECTION = "日期"
            const val START_DATE_LABEL = "开始日期"
            const val PICK_HINT = "选择"
            const val NEXT_BILLING_LABEL = "下次扣费"
            const val AUTO_CALCULATED = "自动计算"
            const val NOTES_LABEL = "备注"
            const val NOTES_PLACEHOLDER = "添加备注..."
        }

        object Detail {
            const val DELETE_TITLE = "确认删除"
            const val DELETE_MESSAGE = "确定要删除这个订阅吗？删除后无法恢复。"
            const val BACK = "返回"
            const val EDIT = "编辑"
            const val DELETE = "删除"
            const val STATUS_ACTIVE = "活跃"
            const val STATUS_CANCELLED = "已取消"
            const val STATUS_EXPIRED = "已过期"
            const val BILLING_CYCLE = "扣费周期"
            const val DAYS_UNTIL_BILLING = "天后扣费"
            const val EXPIRED = "已到期"
            const val SUBSCRIBED = "已订阅"
            const val PROGRESS = "进度"
            const val REMAINING = "剩余"
            const val DAILY = "日均"
            const val MONTHLY = "月均"
            const val YEARLY = "年均"
            const val DURATION = "订阅时长"
            const val YEAR_UNIT = "年"
            const val MONTH_UNIT = "月"
            const val DAY_UNIT = "日"
            const val START_DATE = "开始日期"
            const val NEXT_BILLING = "下次扣费"
            const val CYCLE_INFO = "周期信息"
            const val CURRENCY = "货币"
            const val CYCLE_DAYS = "周期天数"
            const val CYCLE_DAYS_TEMPLATE = "%d天"
            const val DAILY_COST = "日均成本"
            const val NOTES = "备注"
        }

        object Stats {
            const val TITLE = "订阅统计"
            const val BACK = "返回"
            const val YEARLY_PROJECTION = "年度预估"
            const val MONTHLY_AVERAGE = "月均"
            const val DAILY_AVERAGE = "日均"
            const val MONTHLY_EXPENSE = "月度支出"
            const val DAILY_EXPENSE = "日均支出"
            const val EXPIRING_SOON = "7天内到期"
            const val ACTIVE_COUNT = "活跃订阅"
            const val CATEGORY_RATIO = "分类占比"
            const val NO_DATA = "暂无数据"
            const val YEARLY_TOTAL = "年度总计"
            const val BILLING_CALENDAR = "扣费日历"
            const val BILLING_COUNT_TEMPLATE = "%s%d次扣费"
            const val MONTH_YEAR_TEMPLATE = "%d年%s"
            const val TODAY = "今天"
            const val BILLING_DAY = "扣费日"
            const val MONTH_SUFFIX = "月"
            const val MONTH_LABEL_TEMPLATE = "%d%s"
            const val ITEM_COUNT_TEMPLATE = "%d项"
            val WEEK_LABELS = listOf("日", "一", "二", "三", "四", "五", "六")
        }
    }

    /**
     * 礼物模块（:feature:gifts）UI 文案常量。
     *
     * Q-1 修复：原 7 个 .kt 文件中约 50 处中文字面量统一迁移至此。
     * `GiftType.displayName`（实物/电子/食品/服饰/书籍/其他）已由 enum 集中管理，不再迁移。
     * 装饰性终端风格文本（"REC"/"PLAY"）保留原位，不迁移。
     * 联系人名兜底键「未知人物」见 [com.tang.prm.domain.model.DomainFallbacks.UNKNOWN_CONTACT]。
     */
    object Gift {
        object Screen {
            const val TITLE = "磁带收藏室"
            const val ADD_TAPE = "添加磁带"
            const val FILTER = "筛选"
            const val CLEAR = "清除"
        }

        object Empty {
            const val TITLE = "还没有礼物"
            const val ACTION = "添加礼物"
        }

        object Stats {
            const val PLAYER_READY = "播放机就绪"
        }

        object Filter {
            const val DIALOG_TITLE = "筛选磁带"
            const val BY_CONTACT = "按人物筛选"
            const val ALL_TAPES = "全部磁带"
            const val DONE = "完成"
        }

        object Form {
            const val EDIT_TITLE = "编辑礼物"
            const val ADD_TITLE = "新增礼物"
            const val CONTACT_PICKER_TITLE = "选择人物"
            const val CONTACT_LABEL = "关联人物"
            const val CONTACT_HINT = "点击选择关联对象"
            const val CONTACT_DIRECTION_SENT = "送给"
            const val CONTACT_DIRECTION_RECEIVED = "来自"
            const val DIRECTION_LABEL = "收送方向"
            const val DIRECTION_SENT = "送出"
            const val DIRECTION_RECEIVED = "收到"
            const val NAME_LABEL = "礼物名称"
            const val NAME_PLACEHOLDER = "如：机械键盘、护肤品"
            const val CATEGORY_LABEL = "礼物分类"
            const val DATE_LABEL = "日期"
            const val DATE_PICK_HINT = "选择日期"
            const val OCCASION_LABEL = "场合（选填）"
            const val OCCASION_PLACEHOLDER = "如：生日、纪念日"
            const val NOTES_LABEL = "备注（选填）"
            const val NOTES_PLACEHOLDER = "写下关于这份礼物的描述..."
            const val PHOTOS_LABEL = "照片（选填）"
            const val PHOTO_DELETE = "删除"
            const val PHOTO_ADD = "添加照片"
            const val PHOTO_ADD_TITLE = "添加礼物照片"
        }

        object Detail {
            const val TITLE = "磁带详情"
            const val BACK = "返回"
            const val EDIT = "编辑"
            const val DELETE = "删除"
            const val FAVORITE = "收藏"
            const val INFO_TITLE = "磁带信息"
            const val CONTACT_LABEL = "关联人物"
            const val DATE_LABEL = "记录日期"
            const val CATEGORY_LABEL = "礼物分类"
            const val OCCASION_LABEL = "赠送场合"
            const val LOCATION_LABEL = "赠送地点"
            const val MEMO_TITLE = "磁带备注"
            const val PHOTOS_TITLE_TEMPLATE = "影像记录 (%d)"
            const val PHOTO_CONTENT_DESC = "礼物照片"
            const val PHOTO_VIEWER_OPEN = "放大查看照片"
            const val PHOTO_VIEWER_CLOSE = "关闭"
            const val PHOTO_VIEWER_ZOOM_OUT = "缩小"
            const val PHOTO_VIEWER_ZOOM_IN = "放大"
        }

        object Dialog {
            const val DELETE_TITLE = "删除礼物"
            const val DELETE_MESSAGE = "确定要删除这个礼物吗？此操作不可撤销。"
        }

        object Common {
            const val SIDE_A_SENT = "A面 · 送出"
            const val SIDE_B_RECEIVED = "B面 · 收到"
        }

        object Favorite {
            const val DESCRIPTION_TEMPLATE = "来自%s的礼物"
        }
    }
}
