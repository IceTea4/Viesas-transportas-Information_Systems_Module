package org.group1.transport.ui.compose

import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.NavigationBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun NavigationButtonBar(navController: NavController) {
    NavigationBar(
        modifier = Modifier.height(100.dp)
    ) {
        NavigationItem(
            navController = navController,
            route = "busstops",
            icon = Icons.Default.List,
        )

        NavigationItem(
            navController = navController,
            route = "route",
            icon = Icons.Filled.Place,
        )

        NavigationItem(
            navController = navController,
            route = "transport",
            icon = Icons.Filled.Info,
        )
    }
}
