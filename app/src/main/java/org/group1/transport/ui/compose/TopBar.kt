package org.group1.transport.ui.compose

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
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
    onRightArrowClick: () -> Unit = {}
) {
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

    val title = when (currentRoute) {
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
            Text(
                text = title,
                fontSize = 20.sp,
            )
        },
        navigationIcon = {
            if (showLeft) {
                IconButton(onClick = onLeftArrowClick) {
                    Icon(
                        Icons.Filled.AccountCircle,
                        contentDescription = "Left Arrow"
                    )
                }
            }
        },
        actions = {
            if (showRight) {
                IconButton(onClick = onRightArrowClick) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Right Arrow"
                    )
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
        )
    )
}
