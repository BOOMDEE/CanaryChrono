package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.RepeatRule

class Converters {

    @TypeConverter
    fun fromRepeatRule(value: RepeatRule?): String {
        return value?.name ?: RepeatRule.NONE.name
    }

    @TypeConverter
    fun toRepeatRule(value: String?): RepeatRule {
        return try {
            if (value != null) RepeatRule.valueOf(value) else RepeatRule.NONE
        } catch (e: Exception) {
            RepeatRule.NONE
        }
    }

    @TypeConverter
    fun fromStringList(list: List<String>?): String {
        if (list.isNullOrEmpty()) return ""
        // Use a safe delimiter or prefix for encoding list of strings
        return list.joinToString(";;;")
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        return value.split(";;;").filter { it.isNotEmpty() }
    }
}
