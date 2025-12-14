package org.group1.transport.ui.screen.support.view

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.group1.transport.db.MessageDao
import org.group1.transport.db.MessageEntity
import org.group1.transport.db.MessageType
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserDao
import org.group1.transport.db.UserMessageDao
import org.group1.transport.db.UserMessageEntity
import org.group1.transport.notification.NotificationHelper
import java.util.Date

data class SupportTicketState(
    val title: String = "",
    val message: String = "",
    val isLoading: Boolean = false,
    val isSent: Boolean = false,
    val errorMessage: String? = null
)

class SupportOperatorViewModel(
    private val userDao: UserDao,
    private val messageDao: MessageDao,
    private val userMessageDao: UserMessageDao
) : ViewModel() {

    companion object {
        const val OPERATOR_EMAIL = "linas.danusevicius@ktu.edu"
    }

    private val _state = MutableStateFlow(SupportTicketState())
    val state: StateFlow<SupportTicketState> = _state.asStateFlow()

    fun updateTitle(title: String) {
        _state.value = _state.value.copy(title = title, isSent = false, errorMessage = null)
    }

    fun updateMessage(message: String) {
        _state.value = _state.value.copy(message = message, isSent = false, errorMessage = null)
    }

    /**
     * Sends the support ticket:
     * 1. Saves the message to the database
     * 2. Creates a user message link
     * 3. Sends a notification to the user
     * 4. Returns an Intent to open Gmail
     */
    fun sendSupportTicket(context: Context, onEmailIntent: (Intent) -> Unit) {
        val currentState = _state.value

        if (currentState.title.isBlank() || currentState.message.isBlank()) {
            _state.value = _state.value.copy(errorMessage = "Please fill in both title and message")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            try {
                // TODO: Uncomment after login feature is implemented by teammate
                // val userId = SessionManager.loggedInUserId.first()
                // if (userId == null) {
                //     _state.value = _state.value.copy(
                //         isLoading = false,
                //         errorMessage = "You must be logged in to send a support ticket"
                //     )
                //     return@launch
                // }
                // // Get user info for the email
                // val user = userDao.select(userId).first()

                // Temporary: Use dummy user data for testing
                val tempUserId = 1
                val tempUserEmail = "test@example.com"
                val tempUserName = "Test User"

                // 1. Save the message to the database
                val messageId = messageDao.insert(
                    MessageEntity(
                        title = currentState.title,
                        content = currentState.message,
                        dateUntilEvent = Date(),
                        eventTime = null,
                        messageType = MessageType.OPERATOR_MESSAGE,
                        fkTrip = null,
                        fkRoute = null
                    )
                )

                // TODO: Uncomment after login feature is implemented by teammate
                // // 2. Create a user message link
                // userMessageDao.insert(
                //     UserMessageEntity(
                //         status = "SENT",
                //         priority = false,
                //         fkUser = userId,
                //         fkMessage = messageId.toInt()
                //     )
                // )

                // 3. Send a notification to the user about the sent message
                NotificationHelper.sendTripNotification(
                    context = context,
                    notificationId = messageId.toInt(),
                    title = "Support Ticket Sent",
                    content = "Your support ticket '${currentState.title}' has been sent to the operator."
                )

                // 4. Create email intent for Gmail
                // TODO: Uncomment after login feature is implemented by teammate
                // val emailIntent = createEmailIntent(
                //     userEmail = user.email,
                //     userName = "${user.name} ${user.surname}",
                //     title = currentState.title,
                //     message = currentState.message
                // )

                // Temporary: Use dummy user data
                val emailIntent = createEmailIntent(
                    userEmail = tempUserEmail,
                    userName = tempUserName,
                    title = currentState.title,
                    message = currentState.message
                )

                _state.value = SupportTicketState(isSent = true)

                // Trigger the email intent callback
                onEmailIntent(emailIntent)

            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to send support ticket: ${e.message}"
                )
            }
        }
    }

    private fun createEmailIntent(
        userEmail: String,
        userName: String,
        title: String,
        message: String
    ): Intent {
        val emailBody = """
            |Support Ticket from: $userName
            |Email: $userEmail
            |
            |Subject: $title
            |
            |Message:
            |$message
            |
            |---
            |Sent from Transport App
        """.trimMargin()

        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(OPERATOR_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, "Support Ticket: $title")
            putExtra(Intent.EXTRA_TEXT, emailBody)
        }
    }

    fun resetState() {
        _state.value = SupportTicketState()
    }
}

