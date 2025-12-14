package org.group1.transport.ui.screen.support.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserDao

class SettingsViewModel(
    private val userDao: UserDao
) : ViewModel() {

    private val _notificationsEnabled = MutableStateFlow(false)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _showConfirmation = MutableStateFlow<String?>(null)
    val showConfirmation: StateFlow<String?> = _showConfirmation.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init { loadSettings() }

    private fun loadSettings() {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = SessionManager.loggedInUserId.first()
            _isLoggedIn.value = userId != null
            if (userId != null) {
                val user = userDao.select(userId).first()
                _notificationsEnabled.value = user.notifications
            } else {
                _notificationsEnabled.value = false
            }
            _isLoading.value = false
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            _isSaving.value = true
            val userId = SessionManager.loggedInUserId.first()
            if (userId != null) {
                val user = userDao.select(userId).first()
                val updated = user.copy(notifications = enabled)
                userDao.update(updated)
                _notificationsEnabled.value = enabled
                _showConfirmation.value = if (enabled) "Notifications enabled - Choice saved" else "Notifications disabled - Choice saved"
            } else {
                _showConfirmation.value = "Not logged in."
            }
            _isSaving.value = false
            delay(3000)
            _showConfirmation.value = null
        }
    }

    fun logout() {
        viewModelScope.launch {
            SessionManager.logout()
        }
    }

    fun dismissConfirmation() { _showConfirmation.value = null }
}