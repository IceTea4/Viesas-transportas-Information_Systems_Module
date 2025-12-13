@file:OptIn(ExperimentalMaterial3Api::class)

package org.group1.transport.ui.screen.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginScreen(navController: NavHostController, onLoginSuccess: () -> Unit) {
    val viewModel: LoginViewModel = koinViewModel()
    val loginState by viewModel.loginState.collectAsState()
    val screenMode by viewModel.screenMode.collectAsState()
    val registerUiState by viewModel.registerUiState.collectAsState()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) {
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = when (screenMode) {
                ScreenMode.Login -> "Login"
                ScreenMode.RegisterForm -> "Register"
                ScreenMode.CodeConfirm -> "Enter Verification Code"
            },
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        when (screenMode) {
            ScreenMode.Login -> {
                LoginSection(
                    username = username,
                    password = password,
                    onUsernameChange = { username = it },
                    onPasswordChange = { password = it },
                    loginState = loginState,
                    onLoginClick = { viewModel.login(username, password) },
                    onGuestClick = { onLoginSuccess() },
                    onRegisterClick = { viewModel.goToRegisterForm() }
                )
            }
            ScreenMode.RegisterForm -> {
                RegisterFormSection(
                    state = registerUiState,
                    onFieldChange = { field, value -> viewModel.onRegisterFieldChange(field, value) },
                    onSubmitClick = { viewModel.submitRegistrationForm() },
                    onBackToLoginClick = { viewModel.backToLogin() }
                )
            }
            ScreenMode.CodeConfirm -> {
                CodeConfirmSection(
                    generatedCodePreview = registerUiState.generatedCode,
                    errorMessage = registerUiState.errorMessage,
                    onConfirm = { code -> viewModel.confirmCodeAndRegister(code) },
                    onBackToLoginClick = { viewModel.backToLogin() }
                )
            }
        }
    }
}

@Composable
private fun LoginSection(
    username: String,
    password: String,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    loginState: LoginState,
    onLoginClick: () -> Unit,
    onGuestClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    OutlinedTextField(
        value = username,
        onValueChange = onUsernameChange,
        label = { Text("Username") },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text("Password") },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(24.dp))

    when (loginState) {
        is LoginState.Idle, is LoginState.Error -> {
            if (loginState is LoginState.Error) {
                Text(text = loginState.message, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Button(onClick = onLoginClick, modifier = Modifier.fillMaxWidth()) {
                Text("Login")
            }
        }
        is LoginState.Loading -> CircularProgressIndicator()
        is LoginState.Success -> {}
    }

    Spacer(modifier = Modifier.height(16.dp))

    Button(onClick = onGuestClick, modifier = Modifier.fillMaxWidth()) {
        Text("Continue as Guest")
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Register",
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clickable { onRegisterClick() }.padding(top = 8.dp)
    )
}

@Composable
private fun RegisterFormSection(
    state: RegisterUiState,
    onFieldChange: (RegisterField, String) -> Unit,
    onSubmitClick: () -> Unit,
    onBackToLoginClick: () -> Unit
) {
    // Required fields (validation enforces only these)
    OutlinedTextField(
        enabled = !state.isSendingCode,
        value = state.username,
        onValueChange = { onFieldChange(RegisterField.Username, it) },
        label = { Text("Username (required)") },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        enabled = !state.isSendingCode,
        value = state.email,
        onValueChange = { onFieldChange(RegisterField.Email, it) },
        label = { Text("Email (Gmail, required)") },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        enabled = !state.isSendingCode,
        value = state.password,
        onValueChange = { onFieldChange(RegisterField.Password, it) },
        label = { Text("Password (required)") },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(20.dp))

    // Optional fields (won’t block registration if empty)
    OutlinedTextField(
        enabled = !state.isSendingCode,
        value = state.name,
        onValueChange = { onFieldChange(RegisterField.Name, it) },
        label = { Text("Name (optional)") },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        enabled = !state.isSendingCode,
        value = state.surname,
        onValueChange = { onFieldChange(RegisterField.Surname, it) },
        label = { Text("Surname (optional)") },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        enabled = !state.isSendingCode,
        value = state.city,
        onValueChange = { onFieldChange(RegisterField.City, it) },
        label = { Text("City (optional)") },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        enabled = !state.isSendingCode,
        value = state.address,
        onValueChange = { onFieldChange(RegisterField.Address, it) },
        label = { Text("Address (optional)") },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(16.dp))

    state.errorMessage?.let {
        Text(text = it, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(8.dp))
    }

    Button(
        onClick = onSubmitClick,
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.isSendingCode // disable while sending
    ) {
        if (state.isSendingCode) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sending...")
        } else {
            Text("Send Code")
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Back to Login",
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clickable { onBackToLoginClick() }
    )
}

@Composable
private fun CodeConfirmSection(
    generatedCodePreview: String,
    errorMessage: String?,
    onConfirm: (String) -> Unit,
    onBackToLoginClick: () -> Unit
) {
    Spacer(modifier = Modifier.height(12.dp))

    var code by remember { mutableStateOf("") }

    OutlinedTextField(
        value = code,
        onValueChange = {
            val filtered = it.filter { ch -> ch.isDigit() }.take(6)
            code = filtered
        },
        label = { Text("Enter 6-digit code") },
        supportingText = { Text("You have time while the app session is active") },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(12.dp))

    errorMessage?.let {
        Text(text = it, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(8.dp))
    }

    Button(onClick = { onConfirm(code) }, modifier = Modifier.fillMaxWidth()) {
        Text("Confirm Registration")
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Back to Login",
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clickable { onBackToLoginClick() }
    )
}