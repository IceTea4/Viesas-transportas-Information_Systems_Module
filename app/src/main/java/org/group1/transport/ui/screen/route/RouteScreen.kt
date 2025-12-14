package org.group1.transport.ui.screen.route

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserDao
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.group1.transport.ui.screen.support.view.SupportIconsRow
import org.koin.compose.koinInject

@Composable
fun RouteScreen(navController: NavHostController) {

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val userDao: UserDao = koinInject()

    fun navigateIfLoggedIn(route: String) {
        scope.launch {
            if (SessionManager.loggedInUserId.first() != null) {
                navController.navigate(route)
            } else {
                Toast.makeText(context, "You must be logged in to use this feature.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                TopBar(
                    navController,
                    showRight = true,
                    showLeft = true,
                    requireAdminForLeft=true,
                    onLeftArrowClick = {
                        navController.navigate("users")
                    },
                    onRightArrowClick = {
                        navController.navigate("analytics")
                    }
                )
                SupportIconsRow(navController)
            }
        },
        bottomBar = {
            NavigationButtonBar(navController)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Text("future route map page")
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    // Guest access does not require credentials
                    navigateIfLoggedIn("findFastest")
//                    navController.navigate("findFastest")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp)
            ) {
                Text("find route")
            }
        }
    }
}
