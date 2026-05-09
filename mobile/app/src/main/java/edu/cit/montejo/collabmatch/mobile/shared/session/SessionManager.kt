package edu.cit.montejo.collabmatch.mobile.shared.session

import android.content.Context
import edu.cit.montejo.collabmatch.mobile.shared.network.AuthPayload
import edu.cit.montejo.collabmatch.mobile.shared.network.UserDto

class SessionManager(context: Context) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveAuth(payload: AuthPayload) {
        preferences.edit()
            .putString(KEY_ACCESS_TOKEN, payload.accessToken)
            .putString(KEY_REFRESH_TOKEN, payload.refreshToken)
            .putLong(KEY_USER_ID, payload.user.id)
            .putString(KEY_USER_EMAIL, payload.user.email)
            .putString(KEY_USER_FIRST_NAME, payload.user.firstName)
            .putString(KEY_USER_LAST_NAME, payload.user.lastName)
            .putString(KEY_USER_ROLE, payload.user.role)
            .putString(KEY_USER_CREATED_AT, payload.user.createdAt)
            .apply()
    }

    fun saveUser(user: UserDto) {
        preferences.edit()
            .putLong(KEY_USER_ID, user.id)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_FIRST_NAME, user.firstName)
            .putString(KEY_USER_LAST_NAME, user.lastName)
            .putString(KEY_USER_ROLE, user.role)
            .putString(KEY_USER_CREATED_AT, user.createdAt)
            .apply()
    }

    fun getAccessToken(): String? = preferences.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = preferences.getString(KEY_REFRESH_TOKEN, null)

    fun getUser(): UserDto? {
        val id = preferences.getLong(KEY_USER_ID, -1L)
        val email = preferences.getString(KEY_USER_EMAIL, null)
        val firstName = preferences.getString(KEY_USER_FIRST_NAME, null)
        val lastName = preferences.getString(KEY_USER_LAST_NAME, null)
        val role = preferences.getString(KEY_USER_ROLE, null)
        val createdAt = preferences.getString(KEY_USER_CREATED_AT, null)

        return if (id > 0 && email != null && firstName != null && lastName != null && role != null && createdAt != null) {
            UserDto(
                id = id,
                email = email,
                firstName = firstName,
                lastName = lastName,
                role = role,
                createdAt = createdAt
            )
        } else {
            null
        }
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        private const val PREFS_NAME = "collabmatch_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_FIRST_NAME = "user_first_name"
        private const val KEY_USER_LAST_NAME = "user_last_name"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_CREATED_AT = "user_created_at"
    }
}
