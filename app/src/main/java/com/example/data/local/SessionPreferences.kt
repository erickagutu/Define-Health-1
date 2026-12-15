package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "define_health_prefs")

data class UserSessionPrefs(
    val activeUserId: Long? = null,
    val isAdminMode: Boolean = false,
    val dailyReminderEnabled: Boolean = true,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val pushNotificationsEnabled: Boolean = true,
    val emailUpdatesEnabled: Boolean = true
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val ACTIVE_USER_ID = longPreferencesKey("active_user_id")
        val IS_ADMIN_MODE = booleanPreferencesKey("is_admin_mode")
        val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val PUSH_ENABLED = booleanPreferencesKey("push_notifications_enabled")
        val EMAIL_ENABLED = booleanPreferencesKey("email_updates_enabled")
    }

    val sessionFlow: Flow<UserSessionPrefs> = context.dataStore.data.map { prefs ->
        val storedId = prefs[Keys.ACTIVE_USER_ID]
        UserSessionPrefs(
            activeUserId = if (storedId != null && storedId > 0L) storedId else null,
            isAdminMode = prefs[Keys.IS_ADMIN_MODE] ?: false,
            dailyReminderEnabled = prefs[Keys.DAILY_REMINDER_ENABLED] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 9,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            pushNotificationsEnabled = prefs[Keys.PUSH_ENABLED] ?: true,
            emailUpdatesEnabled = prefs[Keys.EMAIL_ENABLED] ?: true
        )
    }

    suspend fun setActiveUser(userId: Long?, adminMode: Boolean = false) {
        context.dataStore.edit { prefs ->
            if (userId != null) {
                prefs[Keys.ACTIVE_USER_ID] = userId
            } else {
                prefs.remove(Keys.ACTIVE_USER_ID)
            }
            prefs[Keys.IS_ADMIN_MODE] = adminMode
        }
    }

    suspend fun setAdminMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ADMIN_MODE] = enabled
        }
    }

    suspend fun setReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_REMINDER_ENABLED] = enabled
            prefs[Keys.REMINDER_HOUR] = hour
            prefs[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setChannelPreferences(pushEnabled: Boolean, emailEnabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PUSH_ENABLED] = pushEnabled
            prefs[Keys.EMAIL_ENABLED] = emailEnabled
        }
    }
}
