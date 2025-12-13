package org.group1.transport.ui.screen.users

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.group1.transport.db.Role
import org.group1.transport.db.UserEntity
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.koin.androidx.compose.koinViewModel

@Composable
fun UsersScreen(navController: NavHostController) {
    val vm: UserAdminViewModel = koinViewModel()
    val ui by vm.ui.collectAsState()
    val users by vm.users.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(
                navController,
                showLeft = true,
                // Back arrow for this screen
                onLeftArrowClick = { navController.popBackStack() },
                showRight = true // star/analytics visible for all users
            )
        },
        bottomBar = { NavigationButtonBar(navController) },
    ) { innerPadding ->
        if (!ui.isAdmin) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Access restricted. Administrator only.")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = ui.query,
                onValueChange = vm::onQueryChange,
                label = { Text("Search by username") },
                modifier = Modifier.fillMaxWidth()
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(users) { user ->
                    UserCard(
                        user = user,
                        onHeaderClick = { vm.onUserSelected(user) },
                        onBlockClick = { vm.requestBlockToggle(user) },
                        onRemoveClick = { vm.requestDelete(user) },
                        onRoleSelected = { role -> vm.changeRole(user, role) }
                    )
                }
            }
        }

        // Info-only dialog
        ui.selectedUser?.let { selected ->
            UserDetailsDialog(
                user = selected,
                onDismiss = { vm.closeDialog() }
            )
        }

        // Confirm block/unblock
        ui.blockConfirmTarget?.let { target ->
            AlertDialog(
                onDismissRequest = vm::cancelBlockToggle,
                title = { Text(if (target.isBlocked) "Unblock user?" else "Block user?") },
                text = { Text("Are you sure you want to ${if (target.isBlocked) "unblock" else "block"} ${target.username}?") },
                confirmButton = { TextButton(onClick = vm::confirmBlockToggle) { Text("Confirm") } },
                dismissButton = { TextButton(onClick = vm::cancelBlockToggle) { Text("Cancel") } }
            )
        }

        // Confirm delete
        ui.deleteConfirmTarget?.let { target ->
            AlertDialog(
                onDismissRequest = vm::cancelDelete,
                title = { Text("Delete user?") },
                text = { Text("Are you sure you want to delete ${target.username}? This action cannot be undone.") },
                confirmButton = { TextButton(onClick = vm::confirmDelete) { Text("Delete") } },
                dismissButton = { TextButton(onClick = vm::cancelDelete) { Text("Cancel") } }
            )
        }

        // Simple message dialog
        ui.message?.let { msg ->
            AlertDialog(
                onDismissRequest = { vm.showMessage(null) },
                confirmButton = {
                    TextButton(onClick = { vm.showMessage(null) }) { Text("OK") }
                },
                title = { Text("Message") },
                text = { Text(msg) }
            )
        }
    }
}

@Composable
private fun UserCard(
    user: UserEntity,
    onHeaderClick: () -> Unit,
    onBlockClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onRoleSelected: (Role) -> Unit
) {
    var roleMenuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp)
            .padding(horizontal = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header area click opens details; controls below do NOT open details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onHeaderClick)
            ) {
                Text(text = "Username: ${user.username}", style = MaterialTheme.typography.titleMedium)
                Text(text = "Name: ${user.name} ${user.surname}".trim())
                Text(text = "Role: ${user.role.name}")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onBlockClick) {
                    Text(if (user.isBlocked) "Unblock" else "Block")
                }

                Box {
                    Button(onClick = { roleMenuExpanded = true }) {
                        Text("Change role")
                    }
                    DropdownMenu(
                        expanded = roleMenuExpanded,
                        onDismissRequest = { roleMenuExpanded = false }
                    ) {
                        Role.entries.forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role.name) },
                                onClick = {
                                    roleMenuExpanded = false
                                    onRoleSelected(role)
                                }
                            )
                        }
                    }
                }

                Button(onClick = onRemoveClick) {
                    Text("Remove")
                }
            }
        }
    }
}

@Composable
private fun UserDetailsDialog(
    user: UserEntity,
    onDismiss: () -> Unit
) {
    var showPassword by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("User details")
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp)
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("ID: ${user.id}")
                Text("Username: ${user.username}")
                Text("Name: ${user.name}")
                Text("Surname: ${user.surname}")
                Text("Email: ${user.email}")

                OutlinedTextField(
                    value = user.password,
                    onValueChange = {},
                    label = { Text("Password") },
                    readOnly = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
                )
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(if (showPassword) "Hide password" else "Show password")
                }

                Text("City: ${user.city}")
                Text("Address: ${user.address}")
                Text("Notifications: ${user.notifications}")
                Text("Blocked: ${user.isBlocked}")
            }
        },
        confirmButton = {
            // No extra Close button; only the X in the title
            Text("")
        }
    )
}