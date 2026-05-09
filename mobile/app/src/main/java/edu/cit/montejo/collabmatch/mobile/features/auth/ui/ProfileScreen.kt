package edu.cit.montejo.collabmatch.mobile.features.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import edu.cit.montejo.collabmatch.mobile.features.auth.data.AuthMode
import edu.cit.montejo.collabmatch.mobile.ui.CollabMatchUiState
import edu.cit.montejo.collabmatch.mobile.shared.ui.components.FeedbackCard

@Composable
fun ProfileScreen(
    paddingValues: PaddingValues,
    uiState: CollabMatchUiState,
    onAuthModeChange: (AuthMode) -> Unit,
    onLoginEmailChange: (String) -> Unit,
    onLoginPasswordChange: (String) -> Unit,
    onRegisterEmailChange: (String) -> Unit,
    onRegisterFirstNameChange: (String) -> Unit,
    onRegisterLastNameChange: (String) -> Unit,
    onRegisterPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onRefreshProfile: () -> Unit,
    onLogout: () -> Unit,
    onDismissMessage: () -> Unit
) {
    val currentUser = uiState.currentUser

    Column(
        modifier = Modifier
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Profile",
            style = MaterialTheme.typography.headlineSmall
        )

        if (!uiState.feedbackMessage.isNullOrBlank()) {
            FeedbackCard(
                message = uiState.feedbackMessage,
                onDismiss = onDismissMessage
            )
        }

        if (uiState.isLoading) {
            Card {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Checking your saved session...",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            return
        }

        if (currentUser != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = currentUser.fullName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = currentUser.email,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Role: ${currentUser.role}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Member since: ${currentUser.createdAt}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Card {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Connected Backend",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "This screen is live against the Spring backend for profile lookup and logout.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onRefreshProfile,
                        enabled = !uiState.isSubmitting
                    ) {
                        Text("Refresh Profile")
                    }
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onLogout,
                        enabled = !uiState.isSubmitting
                    ) {
                        Text("Logout")
                    }
                }
            }
        } else {
            AuthModeToggle(
                selectedMode = uiState.authMode,
                onAuthModeChange = onAuthModeChange
            )

            Card {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.authMode == AuthMode.LOGIN) {
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        EmailField(
                            value = uiState.loginEmail,
                            onValueChange = onLoginEmailChange
                        )
                        PasswordField(
                            value = uiState.loginPassword,
                            onValueChange = onLoginPasswordChange
                        )
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onLogin,
                            enabled = !uiState.isSubmitting
                        ) {
                            Text(if (uiState.isSubmitting) "Signing In..." else "Sign In")
                        }
                    } else {
                        Text(
                            text = "Create Account",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.registerFirstName,
                            onValueChange = onRegisterFirstNameChange,
                            label = { Text("First name") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.registerLastName,
                            onValueChange = onRegisterLastNameChange,
                            label = { Text("Last name") },
                            singleLine = true
                        )
                        EmailField(
                            value = uiState.registerEmail,
                            onValueChange = onRegisterEmailChange
                        )
                        PasswordField(
                            value = uiState.registerPassword,
                            onValueChange = onRegisterPasswordChange
                        )
                        Text(
                            text = "Password must be at least 8 characters, based on the backend validation rules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onRegister,
                            enabled = !uiState.isSubmitting
                        ) {
                            Text(if (uiState.isSubmitting) "Creating Account..." else "Create Account")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthModeToggle(
    selectedMode: AuthMode,
    onAuthModeChange: (AuthMode) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onAuthModeChange(AuthMode.LOGIN) }
        ) {
            Text(if (selectedMode == AuthMode.LOGIN) "Login Selected" else "Login")
        }
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onAuthModeChange(AuthMode.REGISTER) }
        ) {
            Text(if (selectedMode == AuthMode.REGISTER) "Register Selected" else "Register")
        }
    }
}

@Composable
private fun EmailField(
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        label = { Text("Email") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        singleLine = true
    )
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        label = { Text("Password") },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true
    )
}
