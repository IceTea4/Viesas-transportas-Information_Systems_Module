package org.group1.transport.ui.screen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserDao
import org.group1.transport.db.UserEntity
import org.group1.transport.db.Role
import org.group1.transport.network.EmailService

class LoginViewModel(private val userDao: UserDao) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState = _loginState.asStateFlow()

    private val _registerUiState = MutableStateFlow(RegisterUiState())
    val registerUiState = _registerUiState.asStateFlow()

    private val _screenMode = MutableStateFlow(ScreenMode.Login)
    val screenMode = _screenMode.asStateFlow()

    fun setMode(mode: ScreenMode) { _screenMode.value = mode }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            val user = userDao.findByUsername(username).firstOrNull()
            when {
                user == null || user.password != password -> {
                    _loginState.value = LoginState.Error("Invalid username or password")
                }
                user.isBlocked -> {
                    _loginState.value = LoginState.Error("Your account is blocked. Please contact support.")
                }
                else -> {
                    SessionManager.login(user.id)
                    _loginState.value = LoginState.Success
                }
            }
        }
    }

    fun onRegisterFieldChange(field: RegisterField, value: String) {
        _registerUiState.value = when (field) {
            RegisterField.Name -> _registerUiState.value.copy(name = value)
            RegisterField.Surname -> _registerUiState.value.copy(surname = value)
            RegisterField.Email -> _registerUiState.value.copy(email = value)
            RegisterField.Password -> _registerUiState.value.copy(password = value)
            RegisterField.Username -> _registerUiState.value.copy(username = value)
            RegisterField.City -> _registerUiState.value.copy(city = value)
            RegisterField.Address -> _registerUiState.value.copy(address = value)
        }
    }

    fun submitRegistrationForm() {
        val state = _registerUiState.value

        // Prevent double-tap while sending
        if (state.isSendingCode) return

        val errors = validate(state)
        if (errors.isNotEmpty()) {
            _registerUiState.value = state.copy(errorMessage = errors.joinToString("\n"))
            return
        }

        val code = generateCode()
        _registerUiState.value = state.copy(generatedCode = code, errorMessage = null, isSendingCode = true)

        viewModelScope.launch {
            try {
                val sent = EmailService.sendVerificationEmail(email = state.email.trim(), code = code)
                if (sent) {
                    _screenMode.value = ScreenMode.CodeConfirm
                } else {
                    _registerUiState.value = _registerUiState.value.copy(
                        errorMessage = "Failed to send verification email. Please try again."
                    )
                }
            } finally {
                // Always clear sending flag, even on error
                _registerUiState.value = _registerUiState.value.copy(isSendingCode = false)
            }
        }
    }

    fun confirmCodeAndRegister(inputCode: String) {
        val state = _registerUiState.value
        if (inputCode != state.generatedCode) {
            // Wrong code: show message and return to registration form
            _registerUiState.value = state.copy(errorMessage = "Invalid code. Please retry.")
            _screenMode.value = ScreenMode.RegisterForm
            return
        }

        viewModelScope.launch {
            val entity = UserEntity(
                id = 0,
                name = state.name.trim(),
                surname = state.surname.trim(),
                email = state.email.trim(),
                password = state.password,
                username = state.username.trim(),
                city = state.city.trim(),
                address = state.address.trim(),
                notifications = false,
                isBlocked = false,
                role = Role.USER
            )
            val insertId = userDao.insert(entity)
            if (insertId > 0) {
                // Success message while staying on the confirmation screen briefly
                _registerUiState.value = state.copy(errorMessage = "Registration successful! Redirecting to login...")
                // Wait a couple of seconds, then reset and go to Login
                delay(2000)
                _screenMode.value = ScreenMode.Login
                _registerUiState.value = RegisterUiState()
            } else {
                _registerUiState.value = state.copy(errorMessage = "Registration failed. Username or email may already exist.")
            }
        }
    }

    fun backToLogin() {
        _screenMode.value = ScreenMode.Login
        _registerUiState.value = RegisterUiState()
    }

    fun goToRegisterForm() {
        _screenMode.value = ScreenMode.RegisterForm
        _registerUiState.value = RegisterUiState()
    }

    private fun validate(state: RegisterUiState): List<String> {
        val errors = mutableListOf<String>()
        if (!isValidEmail(state.email.trim())) errors += "Email must be a valid Gmail address."
        if (state.password.length < 6) errors += "Password must be at least 6 characters."
        if (state.username.trim().length !in 3..20) errors += "Username must be between 3 and 20 characters."
        return errors
    }

    private fun isValidEmail(email: String): Boolean {
        val pattern = Regex("^[A-Za-z0-9._%+-]+@gmail\\.com$")
        return pattern.matches(email.lowercase())
    }

    private fun generateCode(): String = (100000..999999).random().toString()
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

enum class ScreenMode { Login, RegisterForm, CodeConfirm }

data class RegisterUiState(
    val name: String = "",
    val surname: String = "",
    val email: String = "",
    val password: String = "",
    val username: String = "",
    val city: String = "",
    val address: String = "",
    val notifications: Boolean = false,
    val role: Role = Role.USER,
    val generatedCode: String = "",
    val errorMessage: String? = null,
    val isSendingCode: Boolean = false
)

enum class RegisterField { Name, Surname, Email, Password, Username, City, Address }