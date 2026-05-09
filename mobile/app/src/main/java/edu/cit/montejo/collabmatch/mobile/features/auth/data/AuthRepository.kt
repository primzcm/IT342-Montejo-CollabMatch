package edu.cit.montejo.collabmatch.mobile.features.auth.data

import edu.cit.montejo.collabmatch.mobile.BuildConfig
import edu.cit.montejo.collabmatch.mobile.shared.network.ApiEnvelope
import edu.cit.montejo.collabmatch.mobile.shared.network.AuthPayload
import edu.cit.montejo.collabmatch.mobile.shared.network.CollabMatchApi
import edu.cit.montejo.collabmatch.mobile.shared.network.LoginRequest
import edu.cit.montejo.collabmatch.mobile.shared.network.LogoutRequest
import edu.cit.montejo.collabmatch.mobile.shared.network.RegisterRequest
import edu.cit.montejo.collabmatch.mobile.shared.network.UserDto
import edu.cit.montejo.collabmatch.mobile.shared.session.SessionManager
import org.json.JSONObject
import retrofit2.Response

class AuthRepository(
    private val api: CollabMatchApi,
    private val sessionManager: SessionManager
) {
    fun getStoredUser(): UserDto? = sessionManager.getUser()

    fun hasSession(): Boolean = !sessionManager.getAccessToken().isNullOrBlank()

    suspend fun login(email: String, password: String): RepositoryResult<UserDto> {
        return try {
            val response = api.login(LoginRequest(email = email, password = password))
            handleAuthResponse(response)
        } catch (exception: Exception) {
            RepositoryResult.Error(networkFailureMessage())
        }
    }

    suspend fun register(
        email: String,
        firstName: String,
        lastName: String,
        password: String
    ): RepositoryResult<UserDto> {
        return try {
            val response = api.register(
                RegisterRequest(
                    email = email,
                    firstName = firstName,
                    lastName = lastName,
                    password = password
                )
            )
            handleAuthResponse(response)
        } catch (exception: Exception) {
            RepositoryResult.Error(networkFailureMessage())
        }
    }

    suspend fun fetchCurrentUser(): RepositoryResult<UserDto> {
        return try {
            val response = api.getMe()
            if (response.isSuccessful) {
                val user = response.body()?.data
                if (user != null) {
                    sessionManager.saveUser(user)
                    RepositoryResult.Success(user)
                } else {
                    RepositoryResult.Error("No profile data returned by the server.")
                }
            } else {
                RepositoryResult.Error(extractErrorMessage(response))
            }
        } catch (exception: Exception) {
            RepositoryResult.Error(networkFailureMessage())
        }
    }

    suspend fun logout(): RepositoryResult<Unit> {
        return try {
            val refreshToken = sessionManager.getRefreshToken()
            val response = if (refreshToken.isNullOrBlank()) {
                null
            } else {
                api.logout(LogoutRequest(refreshToken = refreshToken))
            }

            sessionManager.clear()

            if (response == null || response.isSuccessful) {
                RepositoryResult.Success(Unit)
            } else {
                RepositoryResult.Error(extractErrorMessage(response))
            }
        } catch (exception: Exception) {
            sessionManager.clear()
            RepositoryResult.Error(networkFailureMessage())
        }
    }

    fun clearSession() {
        sessionManager.clear()
    }

    private fun handleAuthResponse(
        response: Response<ApiEnvelope<AuthPayload>>
    ): RepositoryResult<UserDto> {
        return if (response.isSuccessful) {
            val authPayload = response.body()?.data
            if (authPayload != null) {
                sessionManager.saveAuth(authPayload)
                RepositoryResult.Success(authPayload.user)
            } else {
                RepositoryResult.Error("The server returned an empty auth response.")
            }
        } else {
            RepositoryResult.Error(extractErrorMessage(response))
        }
    }

    private fun extractErrorMessage(response: Response<*>): String {
        val rawBody = response.errorBody()?.string().orEmpty()
        if (rawBody.isBlank()) {
            return "Request failed with code ${response.code()}."
        }

        return runCatching {
            val json = JSONObject(rawBody)
            val errorObject = json.optJSONObject("error")
            val headline = errorObject?.optString("message").orEmpty()
            val details = errorObject?.opt("details")
            val detailText = when (details) {
                null -> ""
                is JSONObject -> details.keys().asSequence()
                    .joinToString(separator = "\n") { key -> "$key: ${details.optString(key)}" }
                else -> details.toString()
            }

            listOf(headline, detailText)
                .filter { it.isNotBlank() }
                .joinToString(separator = "\n")
                .ifBlank { "Request failed with code ${response.code()}." }
        }.getOrElse {
            "Request failed with code ${response.code()}."
        }
    }

    private fun networkFailureMessage(): String {
        return "Could not reach the backend at ${BuildConfig.API_BASE_URL}. Start the Spring server and try again."
    }
}

sealed interface RepositoryResult<out T> {
    data class Success<T>(val data: T) : RepositoryResult<T>
    data class Error(val message: String) : RepositoryResult<Nothing>
}
