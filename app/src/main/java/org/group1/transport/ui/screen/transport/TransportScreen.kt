package org.group1.transport.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
fun TransportScreen(navController: NavHostController) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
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
                SupportIconsRow(navController)
            }
        },
        bottomBar = {
            NavigationButtonBar(navController)
        },
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Text("transport")
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = {
                // Guest access does not require credentials
                navController.navigate("bus")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("aftobus 67")
        }
    }
//    Scaffold(modifier = Modifier.fillMaxSize(),
//        topBar = {
//            TopBar(navController)
//        },
//        bottomBar = {
//            NavigationButtonBar(navController)
//        },
//    ) { innerPadding ->
//        Text("Transport",
//            modifier = Modifier.padding(innerPadding))
//    }
}
