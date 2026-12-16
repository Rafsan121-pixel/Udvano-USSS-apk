package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeOption
import com.example.data.model.MakerCornerStyle
import com.example.data.model.MakerGlassContrast
import com.example.data.model.MakerUiConfig
import com.example.data.model.MakerUiDensity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.udvabonDataStore by preferencesDataStore(name = "udvabon_prefs")

data class UserPreferencesSnapshot(
    val language: AppLanguage = AppLanguage.BN,
    val themeOption: AppThemeOption = AppThemeOption.GREEN,
    val notificationsEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val appsScriptUrl: String = "",
    val readNoticeIds: Set<String> = emptySet(),
    val makerUiConfig: MakerUiConfig = MakerUiConfig(),
    val apexGliderBestScore: Int = 0,
    val apexGliderGamesPlayed: Int = 0
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme_option")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects_enabled")
        val APPS_SCRIPT_URL = stringPreferencesKey("apps_script_url")
        val READ_NOTICE_IDS = stringSetPreferencesKey("read_notice_ids")
        val MAKER_DENSITY = stringPreferencesKey("maker_density")
        val MAKER_CORNER_STYLE = stringPreferencesKey("maker_corner_style")
        val MAKER_GLASS_CONTRAST = stringPreferencesKey("maker_glass_contrast")
        val MAKER_FONT_SCALE = floatPreferencesKey("maker_font_scale")
        val APEX_GLIDER_BEST_SCORE = intPreferencesKey("apex_glider_best_score")
        val APEX_GLIDER_GAMES_PLAYED = intPreferencesKey("apex_glider_games_played")
    }

    val preferencesFlow: Flow<UserPreferencesSnapshot> = context.udvabonDataStore.data.map { prefs ->
        val density = prefs[Keys.MAKER_DENSITY]?.let {
            runCatching { MakerUiDensity.valueOf(it) }.getOrNull()
        } ?: MakerUiDensity.BALANCED
        val cornerStyle = prefs[Keys.MAKER_CORNER_STYLE]?.let {
            runCatching { MakerCornerStyle.valueOf(it) }.getOrNull()
        } ?: MakerCornerStyle.ROUNDED
        val glassContrast = prefs[Keys.MAKER_GLASS_CONTRAST]?.let {
            runCatching { MakerGlassContrast.valueOf(it) }.getOrNull()
        } ?: MakerGlassContrast.STANDARD
        val fontScale = (prefs[Keys.MAKER_FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.20f)

        UserPreferencesSnapshot(
            language = prefs[Keys.LANGUAGE]?.let {
                runCatching { AppLanguage.valueOf(it) }.getOrNull()
            } ?: AppLanguage.BN,
            themeOption = prefs[Keys.THEME]?.let {
                runCatching { AppThemeOption.valueOf(it) }.getOrNull()
            } ?: AppThemeOption.GREEN,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS] ?: true,
            appsScriptUrl = prefs[Keys.APPS_SCRIPT_URL] ?: "",
            readNoticeIds = prefs[Keys.READ_NOTICE_IDS] ?: emptySet(),
            makerUiConfig = MakerUiConfig(
                density = density,
                cornerStyle = cornerStyle,
                glassContrast = glassContrast,
                fontScale = fontScale
            ),
            apexGliderBestScore = (prefs[Keys.APEX_GLIDER_BEST_SCORE] ?: 0).coerceAtLeast(0),
            apexGliderGamesPlayed = (prefs[Keys.APEX_GLIDER_GAMES_PLAYED] ?: 0).coerceAtLeast(0)
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.udvabonDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setTheme(themeOption: AppThemeOption) {
        context.udvabonDataStore.edit { it[Keys.THEME] = themeOption.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.udvabonDataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.udvabonDataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    suspend fun setMakerUiConfig(config: MakerUiConfig) {
        context.udvabonDataStore.edit { prefs ->
            prefs[Keys.MAKER_DENSITY] = config.density.name
            prefs[Keys.MAKER_CORNER_STYLE] = config.cornerStyle.name
            prefs[Keys.MAKER_GLASS_CONTRAST] = config.glassContrast.name
            prefs[Keys.MAKER_FONT_SCALE] = config.fontScale.coerceIn(0.85f, 1.20f)
        }
    }

    suspend fun resetMakerUiConfig() {
        setMakerUiConfig(MakerUiConfig())
    }

    suspend fun setAppsScriptUrl(url: String) {
        context.udvabonDataStore.edit { it[Keys.APPS_SCRIPT_URL] = url.trim() }
    }

    suspend fun markNoticeRead(noticeId: String) {
        context.udvabonDataStore.edit { prefs ->
            val current = prefs[Keys.READ_NOTICE_IDS] ?: emptySet()
            prefs[Keys.READ_NOTICE_IDS] = current + noticeId
        }
    }

    suspend fun markAllNoticesRead(noticeIds: Collection<String>) {
        if (noticeIds.isEmpty()) return
        context.udvabonDataStore.edit { prefs ->
            val current = prefs[Keys.READ_NOTICE_IDS] ?: emptySet()
            prefs[Keys.READ_NOTICE_IDS] = current + noticeIds
        }
    }

    suspend fun recordApexGliderRun(score: Int) {
        val cleanScore = score.coerceAtLeast(0)
        context.udvabonDataStore.edit { prefs ->
            val prevBest = (prefs[Keys.APEX_GLIDER_BEST_SCORE] ?: 0).coerceAtLeast(0)
            val prevCount = (prefs[Keys.APEX_GLIDER_GAMES_PLAYED] ?: 0).coerceAtLeast(0)
            if (cleanScore > prevBest) {
                prefs[Keys.APEX_GLIDER_BEST_SCORE] = cleanScore
            }
            prefs[Keys.APEX_GLIDER_GAMES_PLAYED] = prevCount + 1
        }
    }
}
