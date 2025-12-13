package org.group1.transport.ui.compose

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import org.group1.transport.db.Role
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserDao
import org.koin.compose.koinInject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    navController: NavController,
    showLeft: Boolean = false,
    showRight: Boolean = false,
    onLeftArrowClick: () -> Unit = {},
    onRightArrowClick: () -> Unit = {},
    requireAdminForLeft: Boolean = false // NEW: hide left button for non-admin when needed
) {
    val userDao: UserDao = koinInject()
    val loggedInId by SessionManager.loggedInUserId.collectAsState(initial = null)
    val loggedInUserFlow = remember(loggedInId) { loggedInId?.let { userDao.select(it) } }
    val loggedInUser = loggedInUserFlow?.collectAsState(initial = null)?.value
    val isAdmin = loggedInUser?.role == Role.ADMINISTRATOR

    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    val currentDate = remember {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("MM - dd")
        val weekday = today.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())
        "${today.format(formatter)}, $weekday"
    }

    val today = remember {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("MM - dd")
        val weekday = today.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())
        "Today - $weekday, ${today.format(formatter)}"
    }

    val routeTitle = when (currentRoute) {
        "route" -> today
        "busstops" -> "BusStops"
        "transport" -> "Transport"
        "newBusStop" -> "Create new Bus Stop"
        "busstopView/{busstopId}" -> "Bus Stop"
        "analytics" -> "Analytics"
        "users" -> "Users"
        else -> currentDate
    }

    CenterAlignedTopAppBar(
        title = {
            val userLabel = when {
                loggedInUser != null -> "${loggedInUser.username} (${loggedInUser.role.name})"
                loggedInId == null -> "Guest (${Role.GUEST.name})"
                else -> "Loading user..."
            }
            androidx.compose.foundation.layout.Column {
                Text(text = routeTitle, fontSize = 20.sp)
                Text(text = userLabel, style = MaterialTheme.typography.bodySmall)
            }
        },
        navigationIcon = {
            if (showLeft && (!requireAdminForLeft || isAdmin)) {
                IconButton(onClick = onLeftArrowClick) {
                    Icon(Icons.Filled.AccountCircle, contentDescription = "Users / Back")
                }
            }
        },
        actions = {
            // Star (analytics) stays visible if showRight is true; no admin gating
            if (showRight) {
                IconButton(onClick = onRightArrowClick) {
                    Icon(Icons.Filled.Star, contentDescription = "Analytics")
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
        )
    )
}