package org.group1.transport.ui.screen.route

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.group1.transport.ui.screen.support.view.SupportIconsRow

@Composable
fun RouteScreen(navController: NavHostController) {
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
            Text("route")
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    // Guest access does not require credentials
                    navController.navigate("findFastest")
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
