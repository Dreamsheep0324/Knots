package com.tang.prm.domain.model

/**
 * 全局 UI 文案常量。
 *
 * Q-6 + D-7 + C-7 修复：原 [EventType] 子对象（MEETUP/CONVERSATION/OTHER）与
 * [EventType] enum 的 displayName 重复且无引用，已删除。事件类型文案统一从
 * `EventType.MEETUP.displayName` 等获取，单一来源。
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
}
