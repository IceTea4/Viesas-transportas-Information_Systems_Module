package org.group1.transport.db

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * A simple object to manage the current user's session.
 */
object SessionManager {

    private val _loggedInUserId = MutableStateFlow<Int?>(null)
    val loggedInUserId = _loggedInUserId.asStateFlow()

    fun login(userId: Int) {
        _loggedInUserId.value = userId
    }

    /*fun logout() {
        _loggedInUserId.value = null
    }*/
}
