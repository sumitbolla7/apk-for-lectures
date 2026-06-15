package com.paramediplus.app.data.local

import android.content.Context
import android.provider.Settings
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.dataStore by preferencesDataStore("paramediplus_session")

class SessionStore(private val context: Context) {
    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")
    private val deviceKey = stringPreferencesKey("device_id")
    private val langKey = stringPreferencesKey("content_lang")
    private val subActiveKey = stringPreferencesKey("sub_active")
    private val subExpiryKey = stringPreferencesKey("sub_expiry")
    private val subPlanKey = stringPreferencesKey("sub_plan")

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[accessKey] }

    val subscriptionFlow: Flow<Triple<Boolean, Long, String>> = context.dataStore.data.map {
        Triple(
            it[subActiveKey] == "true",
            it[subExpiryKey]?.toLongOrNull() ?: 0L,
            it[subPlanKey] ?: ""
        )
    }

    fun contentLanguageFlow(): Flow<String> = context.dataStore.data.map { it[langKey] ?: "en" }

    fun deviceId(): String {
        var id = context.getSharedPreferences("paramediplus", Context.MODE_PRIVATE).getString("device_id", null)
        if (id.isNullOrBlank()) {
            id = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
                ?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            context.getSharedPreferences("paramediplus", Context.MODE_PRIVATE).edit().putString("device_id", id).apply()
        }
        return id
    }

    suspend fun getAccessToken(): String? = context.dataStore.data.map { it[accessKey] }.first()

    suspend fun saveTokens(access: String, refresh: String) {
        context.dataStore.edit {
            it[accessKey] = access
            it[refreshKey] = refresh
        }
    }

    suspend fun setContentLanguage(code: String) {
        context.dataStore.edit { it[langKey] = code }
    }

    suspend fun saveSubscription(active: Boolean, expiry: Long, plan: String) {
        context.dataStore.edit {
            it[subActiveKey] = active.toString()
            it[subExpiryKey] = expiry.toString()
            it[subPlanKey] = plan
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
