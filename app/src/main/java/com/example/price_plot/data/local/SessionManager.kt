package com.example.price_plot.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "price_plot_session")

class SessionManager(private val context: Context) {

    companion object {
        private val KEY_TOKEN       = stringPreferencesKey("auth_token")
        private val KEY_USER_ID     = intPreferencesKey("user_id")
        private val KEY_USERNAME    = stringPreferencesKey("username")
        private val KEY_EMAIL       = stringPreferencesKey("email")
        private val KEY_PROFILE_PIC = stringPreferencesKey("profile_pic_uri")
    }

    // ── Observe token as Flow ─────────────────────────────────────────────────
    val authToken:  Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }
    val userId:     Flow<Int?>    = context.dataStore.data.map { it[KEY_USER_ID] }
    val username:   Flow<String?> = context.dataStore.data.map { it[KEY_USERNAME] }
    val email:      Flow<String?> = context.dataStore.data.map { it[KEY_EMAIL] }
    val profilePicUri: Flow<String?> = context.dataStore.data.map { it[KEY_PROFILE_PIC] }

    suspend fun saveProfilePic(uri: String) {
        context.dataStore.edit { prefs -> prefs[KEY_PROFILE_PIC] = uri }
    }

    suspend fun saveSession(token: String, userId: Int, username: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN]    = token
            prefs[KEY_USER_ID]  = userId
            prefs[KEY_USERNAME] = username
            prefs[KEY_EMAIL]    = email
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
