package org.group1.transport.ui.screen.support.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.group1.transport.db.MessageDao
import org.group1.transport.db.MessageEntity
import org.group1.transport.db.Role
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserDao
import org.group1.transport.db.UserMessageDao
import org.group1.transport.db.UserMessageEntity

data class NotificationWithMessage(
    val userMessage: UserMessageEntity,
    val message: MessageEntity,
    val userName: String? = null // For admin view to show which user the notification belongs to
)

class NotificationsViewModel(
    private val userDao: UserDao,
    private val messageDao: MessageDao,
    private val userMessageDao: UserMessageDao
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<NotificationWithMessage>>(emptyList())
    val notifications: StateFlow<List<NotificationWithMessage>> = _notifications.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _isLoading.value = true

            // TODO: Uncomment after login feature is implemented by teammate
            // val userId = SessionManager.loggedInUserId.first()
            // if (userId != null) {
            //     val currentUser = userDao.select(userId).first()
            //     _isAdmin.value = currentUser.role == Role.ADMINISTRATOR
            //
            //     if (_isAdmin.value) {
            //         // Admin sees all notifications from all users
            //         loadAllNotifications()
            //     } else {
            //         // Regular user sees only their notifications
            //         loadUserNotifications(userId)
            //     }
            // }

            // Temporary: Load all notifications without login check
            _isAdmin.value = true // Temporary: treat as admin for testing
            loadAllNotifications()

            _isLoading.value = false
        }
    }

    private suspend fun loadUserNotifications(userId: Int) {
        val userMessages = userMessageDao.selectByUser(userId).first()
        val notificationsWithMessages = userMessages.mapNotNull { userMessage ->
            val message = messageDao.select(userMessage.fkMessage).first()
            if (message != null) {
                NotificationWithMessage(userMessage, message)
            } else {
                null
            }
        }
        _notifications.value = notificationsWithMessages
    }

    private suspend fun loadAllNotifications() {
        val allUserMessages = userMessageDao.selectAll().first()
        val notificationsWithMessages = allUserMessages.mapNotNull { userMessage ->
            val message = messageDao.select(userMessage.fkMessage).first()
            val user = userDao.select(userMessage.fkUser).first()
            if (message != null) {
                NotificationWithMessage(
                    userMessage = userMessage,
                    message = message,
                    userName = "${user.name} ${user.surname}"
                )
            } else {
                null
            }
        }
        _notifications.value = notificationsWithMessages
    }

    fun markAsRead(userMessageId: Int) {
        viewModelScope.launch {
            val notification = _notifications.value.find { it.userMessage.id == userMessageId }
            notification?.let {
                userMessageDao.update(it.userMessage.copy(status = "READ"))
                loadNotifications()
            }
        }
    }

    /**
     * Toggle priority of a notification (Admin only)
     * High priority = true, Low priority = false
     */
    fun togglePriority(userMessageId: Int) {
        viewModelScope.launch {
            val notification = _notifications.value.find { it.userMessage.id == userMessageId }
            notification?.let {
                val newPriority = !it.userMessage.priority
                userMessageDao.update(it.userMessage.copy(priority = newPriority))
                loadNotifications()
            }
        }
    }

    fun deleteNotification(userMessageId: Int) {
        viewModelScope.launch {
            val notification = _notifications.value.find { it.userMessage.id == userMessageId }
            notification?.let {
                userMessageDao.delete(it.userMessage)
                loadNotifications()
            }
        }
    }
}

