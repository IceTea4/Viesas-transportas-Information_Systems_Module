package org.group1.transport.ui.compose

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun RowScope.NavigationItem(navController: NavController, route: String, icon: ImageVector) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBarItem(
        selected = currentRoute == route,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = route
            )
        },
        onClick = {
            navController.navigate(route) {
                popUpTo(navController.graph.id) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    )
}
