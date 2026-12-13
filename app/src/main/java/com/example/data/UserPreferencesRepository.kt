package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nuPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "nu_cgpa_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val ACTIVE_RECORD_ID = stringPreferencesKey("active_record_id")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode_enabled")
    }

    val languageFlow: Flow<AppLanguage> = context.nuPreferencesDataStore.data.map { prefs ->
        val raw = prefs[Keys.LANGUAGE]
        AppLanguage.entries.firstOrNull { it.name == raw } ?: AppLanguage.BANGLA
    }

    val activeRecordIdFlow: Flow<String?> = context.nuPreferencesDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_RECORD_ID]?.takeIf { it.isNotBlank() }
    }

    val offlineModeFlow: Flow<Boolean> = context.nuPreferencesDataStore.data.map { prefs ->
        prefs[Keys.OFFLINE_MODE] ?: false
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.nuPreferencesDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.name
        }
    }

    suspend fun setActiveRecordId(recordId: String?) {
        context.nuPreferencesDataStore.edit { prefs ->
            if (recordId.isNullOrBlank()) {
                prefs.remove(Keys.ACTIVE_RECORD_ID)
            } else {
                prefs[Keys.ACTIVE_RECORD_ID] = recordId
            }
        }
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        context.nuPreferencesDataStore.edit { prefs ->
            prefs[Keys.OFFLINE_MODE] = enabled
        }
    }
}
