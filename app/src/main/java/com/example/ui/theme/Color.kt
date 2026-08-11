package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppThemeColor(val displayNameZh: String, val displayNameEn: String, val primaryColor: Color) {
    CANARY("金黄 Canary", "Canary Amber", Color(0xFFF5B014)),
    BLUE("宝石蓝 Sapphire", "Sapphire Blue", Color(0xFF2196F3)),
    GREEN("翡翠绿 Emerald", "Emerald Green", Color(0xFF4CAF50)),
    ORANGE("日落橙 Orange", "Sunset Orange", Color(0xFFFF9800)),
    PURPLE("罗兰紫 Purple", "Deep Purple", Color(0xFF9C27B0))
}

val LightBackground = Color(0xFFFDFBF7)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF2EFE9)

val DarkBackground = Color(0xFF141618)
val DarkSurface = Color(0xFF1E2023)
val DarkSurfaceVariant = Color(0xFF282B30)
