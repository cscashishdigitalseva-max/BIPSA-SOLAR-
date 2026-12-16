package com.bipsasolar.customer.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bipsasolar.customer.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bipsaDataStore by preferencesDataStore(name = "bipsa_solar_prefs")

data class LocalSessionUser(
    val uid: String,
    val displayName: String,
    val email: String,
    val isDeveloperPortal: Boolean = false
)

class AppPreferences(private val context: Context) {
    private val keyThemeMode = stringPreferencesKey("theme_mode")
    private val keyOnboardingDone = booleanPreferencesKey("onboarding_done")
    private val keySessionUid = stringPreferencesKey("session_uid")
    private val keySessionName = stringPreferencesKey("session_name")
    private val keySessionEmail = stringPreferencesKey("session_email")
    private val keySessionDevPortal = booleanPreferencesKey("session_dev_portal")

    val themeModeFlow: Flow<AppThemeMode> = context.bipsaDataStore.data.map { prefs ->
        val raw = prefs[keyThemeMode]
        AppThemeMode.entries.firstOrNull { it.name == raw } ?: AppThemeMode.SYSTEM
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.bipsaDataStore.data.map { prefs ->
        prefs[keyOnboardingDone] ?: false
    }

    val currentSessionFlow: Flow<LocalSessionUser?> = context.bipsaDataStore.data.map { prefs ->
        val uid = prefs[keySessionUid]
        if (uid.isNullOrBlank()) {
            null
        } else {
            LocalSessionUser(
                uid = uid,
                displayName = prefs[keySessionName].orEmpty().ifBlank { "BIPSA SOLAR User" },
                email = prefs[keySessionEmail].orEmpty(),
                isDeveloperPortal = prefs[keySessionDevPortal] ?: false
            )
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.bipsaDataStore.edit { prefs ->
            prefs[keyThemeMode] = mode.name
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.bipsaDataStore.edit { prefs ->
            prefs[keyOnboardingDone] = completed
        }
    }

    suspend fun saveSession(user: LocalSessionUser) {
        context.bipsaDataStore.edit { prefs ->
            prefs[keySessionUid] = user.uid
            prefs[keySessionName] = user.displayName
            prefs[keySessionEmail] = user.email
            prefs[keySessionDevPortal] = user.isDeveloperPortal
        }
    }

    suspend fun clearSession() {
        context.bipsaDataStore.edit { prefs ->
            prefs.remove(keySessionUid)
            prefs.remove(keySessionName)
            prefs.remove(keySessionEmail)
            prefs.remove(keySessionDevPortal)
        }
    }
}
