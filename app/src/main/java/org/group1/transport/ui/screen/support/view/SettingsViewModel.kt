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

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            _isLoading.value = true

            // TODO: Uncomment after login feature is implemented by teammate
            // val userId = SessionManager.loggedInUserId.first()
            // if (userId != null) {
            //     val user = userDao.select(userId).first()
            //     _notificationsEnabled.value = user.notifications
            // }

            // Temporary: Set default value without login check
            _notificationsEnabled.value = true

            _isLoading.value = false
        }
    }

    /**
     * Toggle notifications on/off
     * Based on the sequence diagram:
     * - User selects to enable/disable notifications
     * - System saves the choice to database
     * - System shows confirmation message "Choice saved"
     */
    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            _isSaving.value = true

            // TODO: Uncomment after login feature is implemented by teammate
            // val userId = SessionManager.loggedInUserId.first() ?: return@launch
            // val user = userDao.select(userId).first()
            // val updatedUser = user.copy(notifications = enabled)
            // // Save to database
            // userDao.update(updatedUser)

            // Temporary: Just update local state without saving to DB
            _notificationsEnabled.value = enabled

            _isSaving.value = false

            // Show confirmation message
            _showConfirmation.value = if (enabled) {
                "Notifications enabled - Choice saved"
            } else {
                "Notifications disabled - Choice saved"
            }

            // Auto-hide confirmation after 3 seconds
            delay(3000)
            _showConfirmation.value = null
        }
    }

    fun dismissConfirmation() {
        _showConfirmation.value = null
    }
}

