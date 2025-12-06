package org.group1.transport.ui.screen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
            if (user != null && user.password == password) {
                SessionManager.login(user.id)
                _loginState.value = LoginState.Success
            } else {
                _loginState.value = LoginState.Error("Invalid username or password")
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
        val errors = validate(state)
        if (errors.isNotEmpty()) {
            _registerUiState.value = state.copy(errorMessage = errors.joinToString("\n"))
            return
        }

        val code = generateCode()
        _registerUiState.value = state.copy(generatedCode = code, errorMessage = null)

        // Send email for real (will fail until endpoint is configured)
        viewModelScope.launch {
            val sent = EmailService.sendVerificationEmail(email = state.email.trim(), code = code)
            if (sent) {
                _screenMode.value = ScreenMode.CodeConfirm
            } else {
                _registerUiState.value = _registerUiState.value.copy(
                    errorMessage = "Failed to send verification email. Please try again."
                )
            }
        }
    }

    fun confirmCodeAndRegister(inputCode: String) {
        val state = _registerUiState.value
        if (inputCode != state.generatedCode) {
            _registerUiState.value = state.copy(errorMessage = "Invalid code. Please check and try again.")
            return
        }

        viewModelScope.launch {
            val entity = UserEntity(
                id = 0,
                name = state.name.trim(),            // optional
                surname = state.surname.trim(),      // optional
                email = state.email.trim(),
                password = state.password,           // plain for school project; hash in real apps
                username = state.username.trim(),
                city = state.city.trim(),            // optional
                address = state.address.trim(),      // optional
                notifications = false,               // removed from UI; default false (can toggle later)
                isBlocked = false,
                role = Role.USER                     // force USER
            )
            val insertId = userDao.insert(entity)
            if (insertId > 0) {
                SessionManager.login(insertId.toInt())
                _loginState.value = LoginState.Success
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
        // Optional fields: no errors added for empty name/surname/city/address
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
    val notifications: Boolean = false, // default false; no UI toggle during registration
    val role: Role = Role.USER,
    val generatedCode: String = "",
    val errorMessage: String? = null
)

enum class RegisterField { Name, Surname, Email, Password, Username, City, Address }