package com.example.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode(val titleMy: String, val titlePao: String, val titleEn: String) {
    SYSTEM("စနစ်ပုံသေ", "စနစ်မူသေ", "System Default"),
    LIGHT("အလင်း (Light)", "အရောင်ꩪဗွာ", "Light"),
    DARK("အမှောင် (Dark)", "အရောင်ꩪဖြေင်း", "Dark")
}

object ThemePreference {
    private const val PREFS_NAME = "pao_farm_settings"
    private const val KEY_THEME = "app_theme_mode"

    fun getThemeMode(context: Context): AppThemeMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val name = prefs.getString(KEY_THEME, AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name
        return try {
            AppThemeMode.valueOf(name)
        } catch (e: Exception) {
            AppThemeMode.SYSTEM
        }
    }

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME, mode.name).apply()
    }
}

private val DarkColorScheme = darkColorScheme(
    primary = ForestGreenDark,
    onPrimary = Color(0xFF003919),
    primaryContainer = DarkGreenContainer,
    onPrimaryContainer = Color(0xFF90F7B4),
    secondary = FreshGreenDark,
    onSecondary = Color(0xFF003A1B),
    secondaryContainer = Color(0xFF1D5130),
    onSecondaryContainer = Color(0xFFB1F4C6),
    tertiary = HarvestGold,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = LightGreenContainer,
    onPrimaryContainer = OnGreenContainer,
    secondary = FreshGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6F5DE),
    onSecondaryContainer = Color(0xFF0B3A1C),
    tertiary = HarvestGold,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight
)

@Composable
fun PaoFarmTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    darkTheme: Boolean = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    },
    content: @Composable () -> Unit
) {
    // Keep custom brand colors prominent for PA.O FARM
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
