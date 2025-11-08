package org.group1.transport.ui.screen.support.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController

@Composable
fun SupportIconsRow(navController: NavHostController) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        IconButton(onClick = { navController.navigate("support/setting") }) {
            Icon(Icons.Filled.Settings, contentDescription = "Settings")
        }
        IconButton(onClick = { navController.navigate("support/notifications") }) {
            Icon(Icons.Filled.Notifications, contentDescription = "Notifications")
        }
        IconButton(onClick = { navController.navigate("support/operator") }) {
            Icon(Icons.Filled.Person, contentDescription = "Support Operator")
        }
        IconButton(onClick = { navController.navigate("support/help") }) {
            Icon(Icons.Filled.ChatBubble, contentDescription = "Help Chat")
        }
    }
}
