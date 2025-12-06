package org.group1.transport.ui.compose

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserDao
import org.koin.compose.koinInject

@Composable
fun UserBadge() {
    val userDao: UserDao = koinInject()
    val loggedInId by SessionManager.loggedInUserId.collectAsState(initial = null)

    if (loggedInId == null) {
        Text(text = "")
        return
    }

    val userFlow = userDao.select(loggedInId!!)
    val user = userFlow.collectAsState(initial = null).value

    val label = if (user != null) {
        "${user.username} (${user.role.name})"
    } else {
        "Loading..."
    }
    Text(text = label)
}