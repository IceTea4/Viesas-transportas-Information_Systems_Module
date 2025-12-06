package org.group1.transport.ui.screen.analytics

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.group1.transport.db.Role
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserDao
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.koin.compose.koinInject

@Composable
fun AnalyticsScreen(navController: NavHostController, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val userDao: UserDao = koinInject()

    fun navigateIfLoggedIn(route: String) {
        scope.launch {
            if (SessionManager.loggedInUserId.first() != null) {
                navController.navigate(route)
            } else {
                Toast.makeText(context, "You must be logged in to view analytics.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun navigateIfAdmin(route: String) {
        scope.launch {
            val userId = SessionManager.loggedInUserId.first()
            if (userId != null) {
                val user = userDao.select(userId).first()
                if (user.role == Role.ADMINISTRATOR) {
                    navController.navigate(route)
                } else {
                    Toast.makeText(context, "This feature is for administrators only.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "You must be logged in to view analytics.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopBar(
                navController,
                showLeft = true,
                onLeftArrowClick = {
                    navController.navigate("route")
                },
            )
        },
        bottomBar = {
            NavigationButtonBar(navController)
        },
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                "Analytics Subsystem",
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { navigateIfLoggedIn("analytics/BusStop") },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Bus Stop Analytics")
            }

            Button(
                onClick = { navigateIfLoggedIn("analytics/PeakHours") },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Peak Hours Analysis")
            }

            Button(
                onClick = { navigateIfAdmin("analytics/RouteEffectivenessBalance") },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Route Effectiveness Balance")
            }

            Button(
                onClick = { navigateIfLoggedIn("analytics/TransportType") },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Transport Type Analytics")
            }

            Button(
                onClick = { navigateIfLoggedIn("analytics/TripList") },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("User Trip List")
            }
        }
    }
}
