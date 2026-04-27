package com.sph.exambrowser.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "sph_exam_browser_session")

data class AdminSessionCache(
    val id: String,
    val fullName: String,
    val email: String,
    val token: String,
    val isSuperAdmin: Boolean,
    val lastLoginAt: String,
)

@Singleton
class SessionDataStoreManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val adminId = stringPreferencesKey("admin_id")
        val adminName = stringPreferencesKey("admin_name")
        val adminEmail = stringPreferencesKey("admin_email")
        val adminToken = stringPreferencesKey("admin_token")
        val adminIsSuperAdmin = stringPreferencesKey("admin_is_super_admin")
        val adminLastLoginAt = stringPreferencesKey("admin_last_login_at")
        val currentRole = stringPreferencesKey("current_role")
        val currentExamSessionId = stringPreferencesKey("current_exam_session_id")
        val appConfigCache = stringPreferencesKey("app_config_cache")
        val examModeActive = stringPreferencesKey("exam_mode_active")
        val leaveAppDetected = stringPreferencesKey("leave_app_detected")
    }

    val currentRoleFlow: Flow<String?> = context.sessionDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs -> prefs[Keys.currentRole] }

    val currentExamSessionIdFlow: Flow<String?> = context.sessionDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs -> prefs[Keys.currentExamSessionId] }

    val adminSessionFlow: Flow<AdminSessionCache?> = context.sessionDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs ->
            val id = prefs[Keys.adminId] ?: return@map null
            val fullName = prefs[Keys.adminName].orEmpty()
            val email = prefs[Keys.adminEmail].orEmpty()
            val token = prefs[Keys.adminToken].orEmpty()
            val isSuperAdmin = prefs[Keys.adminIsSuperAdmin].orEmpty().toBoolean()
            val lastLoginAt = prefs[Keys.adminLastLoginAt].orEmpty()
            AdminSessionCache(
                id = id,
                fullName = fullName,
                email = email,
                token = token,
                isSuperAdmin = isSuperAdmin,
                lastLoginAt = lastLoginAt,
            )
        }

    val appConfigCacheFlow: Flow<String?> = context.sessionDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs -> prefs[Keys.appConfigCache] }

    val examModeActiveFlow: Flow<Boolean> = context.sessionDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs -> prefs[Keys.examModeActive].orEmpty().toBoolean() }

    val leaveAppDetectedFlow: Flow<Boolean> = context.sessionDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs -> prefs[Keys.leaveAppDetected].orEmpty().toBoolean() }

    suspend fun saveAdminSession(session: AdminSessionCache) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.adminId] = session.id
            prefs[Keys.adminName] = session.fullName
            prefs[Keys.adminEmail] = session.email
            prefs[Keys.adminToken] = session.token
            prefs[Keys.adminIsSuperAdmin] = session.isSuperAdmin.toString()
            prefs[Keys.adminLastLoginAt] = session.lastLoginAt
        }
    }

    suspend fun clearAdminSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(Keys.adminId)
            prefs.remove(Keys.adminName)
            prefs.remove(Keys.adminEmail)
            prefs.remove(Keys.adminToken)
            prefs.remove(Keys.adminIsSuperAdmin)
            prefs.remove(Keys.adminLastLoginAt)
        }
    }

    suspend fun setCurrentRole(role: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.currentRole] = role
        }
    }

    suspend fun setCurrentExamSessionId(sessionId: String?) {
        context.sessionDataStore.edit { prefs ->
            if (sessionId == null) {
                prefs.remove(Keys.currentExamSessionId)
            } else {
                prefs[Keys.currentExamSessionId] = sessionId
            }
        }
    }

    suspend fun cacheAppConfig(rawJson: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.appConfigCache] = rawJson
        }
    }

    suspend fun setExamModeActive(isActive: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.examModeActive] = isActive.toString()
        }
    }

    suspend fun setLeaveAppDetected(detected: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.leaveAppDetected] = detected.toString()
        }
    }
}
