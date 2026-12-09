package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.udvabonDataStore by preferencesDataStore(name = "udvabon_prefs")

data class UserPreferencesSnapshot(
    val language: AppLanguage = AppLanguage.BN,
    val themeOption: AppThemeOption = AppThemeOption.GREEN,
    val notificationsEnabled: Boolean = true,
    val appsScriptUrl: String = "",
    val readNoticeIds: Set<String> = emptySet()
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme_option")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val APPS_SCRIPT_URL = stringPreferencesKey("apps_script_url")
        val READ_NOTICE_IDS = stringSetPreferencesKey("read_notice_ids")
    }

    val preferencesFlow: Flow<UserPreferencesSnapshot> = context.udvabonDataStore.data.map { prefs ->
        UserPreferencesSnapshot(
            language = prefs[Keys.LANGUAGE]?.let {
                runCatching { AppLanguage.valueOf(it) }.getOrNull()
            } ?: AppLanguage.BN,
            themeOption = prefs[Keys.THEME]?.let {
                runCatching { AppThemeOption.valueOf(it) }.getOrNull()
            } ?: AppThemeOption.GREEN,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            appsScriptUrl = prefs[Keys.APPS_SCRIPT_URL] ?: "",
            readNoticeIds = prefs[Keys.READ_NOTICE_IDS] ?: emptySet()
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
}
