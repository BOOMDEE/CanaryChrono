package com.example.util

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.theme.AppThemeColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class AppLanguage(val code: String, val labelZh: String, val labelEn: String) {
    SYSTEM("system", "跟随系统", "Follow System"),
    ZH("zh", "简体中文", "Simplified Chinese"),
    EN("en", "English", "English")
}

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("canary_chrono_prefs", Context.MODE_PRIVATE)

    private val _language = MutableStateFlow(getSavedLanguage())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _themeColor = MutableStateFlow(getSavedThemeColor())
    val themeColor: StateFlow<AppThemeColor> = _themeColor.asStateFlow()

    fun setLanguage(appLanguage: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, appLanguage.code).apply()
        _language.value = appLanguage
    }

    private fun getSavedLanguage(): AppLanguage {
        val code = prefs.getString(KEY_LANGUAGE, AppLanguage.SYSTEM.code)
        return AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.SYSTEM
    }

    fun setThemeColor(color: AppThemeColor) {
        prefs.edit().putString(KEY_THEME_COLOR, color.name).apply()
        _themeColor.value = color
    }

    private fun getSavedThemeColor(): AppThemeColor {
        val name = prefs.getString(KEY_THEME_COLOR, AppThemeColor.CANARY.name)
        return try {
            if (name != null) AppThemeColor.valueOf(name) else AppThemeColor.CANARY
        } catch (e: Exception) {
            AppThemeColor.CANARY
        }
    }

    companion object {
        private const val KEY_LANGUAGE = "key_app_language"
        private const val KEY_THEME_COLOR = "key_theme_color"
    }
}

object LocalizedStrings {

    fun isChinese(appLanguage: AppLanguage): Boolean {
        return when (appLanguage) {
            AppLanguage.ZH -> true
            AppLanguage.EN -> false
            AppLanguage.SYSTEM -> {
                val sysLang = Locale.getDefault().language
                sysLang.startsWith("zh")
            }
        }
    }

    fun appSubtitle(appLanguage: AppLanguage) = if (isChinese(appLanguage))
        "测量你真正投入时间的简单任务清单" else "A simple task list that measures actual time spent"

    fun searchPlaceholder(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "搜索任务..." else "Search tasks..."
    fun newTask(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "新建任务" else "New Task"
    fun editTask(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "编辑任务" else "Edit Task"
    fun titleLabel(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "任务标题 *" else "Title *"
    fun titleRequired(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "标题不能为空" else "Title is required"
    fun estimatedLabel(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "预计完成时间 (例: 30min, 1h)" else "Estimated Time (e.g. 30min, 1h)"
    fun actualLabel(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "实际完成时间 (手动/Auto)" else "Actual Time (Manual/Auto)"
    fun actualPlaceholder(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "可手动输入例: 40min，或通过计时器自动记录" else "Input e.g. 40min, or record via timer"
    fun timingProgress(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "▶ 正在计时" else "▶ Timing in Progress"
    fun timerStatus(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "⏱ 计时状态" else "⏱ Timer Status"
    fun startTimer(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "开始计时" else "Start Timer"
    fun pauseTimer(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "暂停" else "Pause"
    fun complete(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "完成" else "Complete"
    fun notesLabel(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "备注 (Markdown)" else "Notes (Markdown)"
    fun notesPlaceholder(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "手动输入 Markdown 格式:\n# 标题\n- 列表项\n**粗体**" else "Enter Markdown text:\n# Header\n- Item\n**Bold**"
    fun listsLabel(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "所属列表" else "Lists"
    fun repeatLabel(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "重复规则" else "Repeat Rule"
    fun remindersLabel(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "提醒列表" else "Reminders"
    fun remindersPlaceholder(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "每行一个提醒时间:\n2026-08-12 09:00\n2026-08-12 15:00" else "One per line:\n2026-08-12 09:00\n2026-08-12 15:00"
    fun addTime(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "+ 添加时间" else "+ Add Time"
    fun save(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "保存" else "Save"
    fun cancel(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "取消" else "Cancel"
    fun estimated(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "预计" else "Est"
    fun actual(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "实际" else "Act"
    fun variance(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "偏差" else "Variance"
    fun inProgress(appLanguage: AppLanguage, count: Int) = if (isChinese(appLanguage)) "进行中 ($count)" else "In Progress ($count)"
    fun completedHeader(appLanguage: AppLanguage, count: Int) = if (isChinese(appLanguage)) "已完成 ($count)" else "Completed ($count)"
    fun noTasksTitle(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "暂无任务" else "No tasks"
    fun noTasksDesc(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "点击下方按钮新建任务，开始记录真正投入的时间" else "Tap below to create a task and track actual time spent"
    fun addList(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "＋ 新列表" else "＋ New List"
    fun newListTitle(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "新建自定义列表" else "New Custom List"
    fun listNameLabel(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "列表名称" else "List Name"

    fun repeatName(rule: com.example.data.model.RepeatRule, appLanguage: AppLanguage): String {
        val isZh = isChinese(appLanguage)
        return when (rule) {
            com.example.data.model.RepeatRule.NONE -> if (isZh) "不重复" else "None"
            com.example.data.model.RepeatRule.DAILY -> if (isZh) "每天" else "Daily"
            com.example.data.model.RepeatRule.WEEKLY -> if (isZh) "每周" else "Weekly"
            com.example.data.model.RepeatRule.MONTHLY -> if (isZh) "每月" else "Monthly"
        }
    }

    fun settingsTitle(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "设置" else "Settings"
    fun languageSetting(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "应用语言" else "App Language"
    fun themeColorSetting(appLanguage: AppLanguage) = if (isChinese(appLanguage)) "主题颜色" else "Theme Color"
}
