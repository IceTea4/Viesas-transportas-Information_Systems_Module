package org.group1.transport.ui.screen.route

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar

@Composable
fun RouteScreen(navController: NavHostController) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(
                navController,
                showRight = true,
                showLeft = true,
                onLeftArrowClick = {
                    navController.navigate("users")
                },
                onRightArrowClick = {
                    navController.navigate("analytics")
                }
            )
        },
        bottomBar = {
            NavigationButtonBar(navController)
        },
    ) { innerPadding ->
        Text("Route",
            modifier = Modifier.padding(innerPadding))
    }
}
