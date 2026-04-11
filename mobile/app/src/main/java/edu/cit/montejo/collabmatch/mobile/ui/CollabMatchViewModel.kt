package edu.cit.montejo.collabmatch.mobile.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.cit.montejo.collabmatch.mobile.data.model.AuthMode
import edu.cit.montejo.collabmatch.mobile.data.model.Project
import edu.cit.montejo.collabmatch.mobile.data.model.SampleProjects
import edu.cit.montejo.collabmatch.mobile.data.network.NetworkModule
import edu.cit.montejo.collabmatch.mobile.data.network.UserDto
import edu.cit.montejo.collabmatch.mobile.data.repository.AuthRepository
import edu.cit.montejo.collabmatch.mobile.data.repository.RepositoryResult
import edu.cit.montejo.collabmatch.mobile.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollabMatchUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val currentUser: UserDto? = null,
    val authMode: AuthMode = AuthMode.LOGIN,
    val loginEmail: String = "",
    val loginPassword: String = "",
    val registerEmail: String = "",
    val registerFirstName: String = "",
    val registerLastName: String = "",
    val registerPassword: String = "",
    val searchQuery: String = "",
    val feedbackMessage: String? = null,
    val featuredProjects: List<Project> = SampleProjects.featured
) {
    val filteredProjects: List<Project>
        get() {
            if (searchQuery.isBlank()) return featuredProjects
            val query = searchQuery.trim().lowercase()
            return featuredProjects.filter { project ->
                project.title.lowercase().contains(query) ||
                    project.summary.lowercase().contains(query) ||
                    project.skills.any { it.lowercase().contains(query) }
            }
        }
}

class CollabMatchViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        CollabMatchUiState(
            currentUser = authRepository.getStoredUser()
        )
    )
    val uiState: StateFlow<CollabMatchUiState> = _uiState.asStateFlow()

    init {
        restoreSession()
    }

    fun updateLoginEmail(value: String) {
        _uiState.update { it.copy(loginEmail = value) }
    }

    fun updateLoginPassword(value: String) {
        _uiState.update { it.copy(loginPassword = value) }
    }

    fun updateRegisterEmail(value: String) {
        _uiState.update { it.copy(registerEmail = value) }
    }

    fun updateRegisterFirstName(value: String) {
        _uiState.update { it.copy(registerFirstName = value) }
    }

    fun updateRegisterLastName(value: String) {
        _uiState.update { it.copy(registerLastName = value) }
    }

    fun updateRegisterPassword(value: String) {
        _uiState.update { it.copy(registerPassword = value) }
    }

    fun updateSearchQuery(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun changeAuthMode(mode: AuthMode) {
        _uiState.update { it.copy(authMode = mode, feedbackMessage = null) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun announce(message: String) {
        _uiState.update { it.copy(feedbackMessage = message) }
    }

    fun login() {
        val state = _uiState.value
        if (state.loginEmail.isBlank() || state.loginPassword.isBlank()) {
            announce("Enter both email and password to sign in.")
            return
        }

        submitAuth {
            authRepository.login(
                email = state.loginEmail.trim(),
                password = state.loginPassword
            )
        }
    }

    fun register() {
        val state = _uiState.value
        if (
            state.registerEmail.isBlank() ||
            state.registerFirstName.isBlank() ||
            state.registerLastName.isBlank() ||
            state.registerPassword.isBlank()
        ) {
            announce("Complete all registration fields before creating an account.")
            return
        }

        submitAuth {
            authRepository.register(
                email = state.registerEmail.trim(),
                firstName = state.registerFirstName.trim(),
                lastName = state.registerLastName.trim(),
                password = state.registerPassword
            )
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, feedbackMessage = null) }
            when (val result = authRepository.fetchCurrentUser()) {
                is RepositoryResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = result.data,
                            feedbackMessage = "Profile refreshed from the backend."
                        )
                    }
                }

                is RepositoryResult.Error -> {
                    authRepository.clearSession()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = null,
                            feedbackMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val result = authRepository.logout()
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    currentUser = null,
                    loginPassword = "",
                    registerPassword = "",
                    feedbackMessage = when (result) {
                        is RepositoryResult.Success -> "You have been logged out."
                        is RepositoryResult.Error -> "Session cleared locally. ${result.message}"
                    }
                )
            }
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            if (!authRepository.hasSession()) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            when (val result = authRepository.fetchCurrentUser()) {
                is RepositoryResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = result.data
                        )
                    }
                }

                is RepositoryResult.Error -> {
                    authRepository.clearSession()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = null,
                            feedbackMessage = "Stored session expired. Please sign in again."
                        )
                    }
                }
            }
        }
    }

    private fun submitAuth(block: suspend () -> RepositoryResult<UserDto>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            when (val result = block()) {
                is RepositoryResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            currentUser = result.data,
                            loginPassword = "",
                            registerPassword = "",
                            feedbackMessage = "Welcome, ${result.data.firstName}."
                        )
                    }
                }

                is RepositoryResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = result.message
                        )
                    }
                }
            }
        }
    }
}

class CollabMatchViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val sessionManager = SessionManager(context)
        val api = NetworkModule.createApi(sessionManager)
        val repository = AuthRepository(api, sessionManager)
        return CollabMatchViewModel(repository) as T
    }
}
