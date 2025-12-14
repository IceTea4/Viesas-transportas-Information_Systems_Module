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
import org.group1.transport.db.MessageType
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserMessageDao
import org.group1.transport.db.UserMessageEntity
import org.group1.transport.network.ChatMessage
import org.group1.transport.network.GeminiApiService
import java.util.Date

data class HelpChatState(
    val messages: List<ChatMessage> = emptyList(),
    val currentInput: String = "",
    val isLoading: Boolean = false,
    val isChatEnded: Boolean = false,
    val endReason: String? = null, // "SOLVED" or "UNSOLVABLE"
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val isCheckingLogin: Boolean = true
)

class HelpChatViewModel(
    private val geminiApiService: GeminiApiService,
    private val messageDao: MessageDao,
    private val userMessageDao: UserMessageDao
) : ViewModel() {

    private val _state = MutableStateFlow(HelpChatState())
    val state: StateFlow<HelpChatState> = _state.asStateFlow()

    init {
        checkLoginAndInitialize()
    }

    private fun checkLoginAndInitialize() {
        viewModelScope.launch {
            val userId = SessionManager.loggedInUserId.first()
            val isLoggedIn = userId != null
            _state.value = _state.value.copy(
                isLoggedIn = isLoggedIn,
                isCheckingLogin = false
            )
            if (isLoggedIn) {
                // Add initial greeting message only if logged in
                addBotMessage("Hello! I'm your AI assistant for Viešas Transportas app. How can I help you today?")
            }
        }
    }

    fun updateInput(text: String) {
        _state.value = _state.value.copy(currentInput = text, error = null)
    }

    fun sendMessage() {
        val currentInput = _state.value.currentInput.trim()
        if (currentInput.isEmpty() || _state.value.isLoading || _state.value.isChatEnded) return

        // Add user message to chat
        addUserMessage(currentInput)
        _state.value = _state.value.copy(currentInput = "", isLoading = true, error = null)

        viewModelScope.launch {
            val result = geminiApiService.sendMessage(currentInput)

            result.fold(
                onSuccess = { aiResponse ->
                    // Save the conversation to database
                    saveToDatabase(currentInput, aiResponse.message)

                    if (aiResponse.status == "SOLVABLE") {
                        // Problem is solvable - show the response
                        addBotMessage(aiResponse.message)
                        _state.value = _state.value.copy(isLoading = false)
                    } else {
                        // Problem is not solvable - end the chat
                        addBotMessage("I'm sorry, but I cannot solve this problem. ${aiResponse.message}\n\nPlease contact our support team for further assistance.")
                        _state.value = _state.value.copy(
                            isLoading = false,
                            isChatEnded = true,
                            endReason = "UNSOLVABLE"
                        )
                    }
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Failed to get response: ${exception.message}"
                    )
                    addBotMessage("Sorry, I encountered an error. Please try again or contact support.")
                }
            )
        }
    }

    /**
     * User marks the problem as solved - close the chat
     */
    fun markAsSolved() {
        addBotMessage("Great! I'm glad I could help. Have a nice day! 😊")
        _state.value = _state.value.copy(
            isChatEnded = true,
            endReason = "SOLVED"
        )
    }

    /**
     * User marks the problem as not solved - end chat and suggest contact support
     */
    fun markAsNotSolved() {
        addBotMessage("I'm sorry I couldn't fully resolve your issue. Please contact our support team at support@transport.com or use the 'Contact Support' feature for personalized help.")
        _state.value = _state.value.copy(
            isChatEnded = true,
            endReason = "UNSOLVABLE"
        )
    }

    /**
     * Reset the chat to start a new conversation
     */
    fun resetChat() {
        _state.value = HelpChatState()
        addBotMessage("Hello! I'm your AI assistant for Viešas Transportas app. How can I help you today?")
    }

    private fun addUserMessage(content: String) {
        val newMessage = ChatMessage(content = content, isFromUser = true)
        _state.value = _state.value.copy(
            messages = _state.value.messages + newMessage
        )
    }

    private fun addBotMessage(content: String) {
        val newMessage = ChatMessage(content = content, isFromUser = false)
        _state.value = _state.value.copy(
            messages = _state.value.messages + newMessage
        )
    }

    /**
     * Save the conversation to the database
     */
    private suspend fun saveToDatabase(userQuestion: String, aiResponse: String) {
        try {
            // TODO: Uncomment after login feature is implemented by teammate
            // val userId = SessionManager.loggedInUserId.first() ?: return

            // Save the AI response as a message
            val messageId = messageDao.insert(
                MessageEntity(
                    title = "AI Chat: ${userQuestion.take(50)}${if (userQuestion.length > 50) "..." else ""}",
                    content = "Q: $userQuestion\n\nA: $aiResponse",
                    dateUntilEvent = Date(),
                    eventTime = null,
                    messageType = MessageType.AI_MESSAGE,
                    fkTrip = null,
                    fkRoute = null
                )
            )

            // TODO: Uncomment after login feature is implemented by teammate
            // // Link to user
            // userMessageDao.insert(
            //     UserMessageEntity(
            //         status = "READ",
            //         priority = false,
            //         fkUser = userId,
            //         fkMessage = messageId.toInt()
            //     )
            // )
        } catch (e: Exception) {
            // Silently fail - chat should still work
        }
    }
}

