package org.group1.transport.ui.screen.users

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
                showRight = true, // will auto-hide if not admin via TopBar logic
                onLeftArrowClick = { navController.popBackStack() },
                onRightArrowClick = { /* maybe navigate to route (already wired elsewhere) */ }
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
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(users) { user ->
                    UserCard(user = user, onClick = { vm.onUserSelected(user) })
                }
            }
        }

        // Details dialog and confirmations
        val selected = ui.selectedUser
        if (selected != null) {
            UserDetailsDialog(
                user = selected,
                onDismiss = { vm.closeDialog() },
                onBlockRequest = { vm.requestBlockToggle(selected) },
                onDeleteRequest = { vm.requestDelete(selected) },
                onRoleChange = { role -> vm.changeRole(selected, role) },
                message = ui.message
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
    }
}

@Composable
private fun UserCard(user: UserEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .padding(horizontal = 4.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = "Username: ${user.username}", style = MaterialTheme.typography.titleMedium)
            Text(text = "Name: ${user.name} ${user.surname}".trim())
            Text(text = "Email: ${user.email}")
            Text(text = "Role: ${user.role.name}")
            Text(text = "Blocked: ${user.isBlocked}")
            Text(text = "City: ${user.city}")
            Text(text = "Address: ${user.address}")
        }
    }
}

@Composable
private fun UserDetailsDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onBlockRequest: () -> Unit,
    onDeleteRequest: () -> Unit,
    onRoleChange: (Role) -> Unit,
    message: String?
) {
    var showPassword by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(user.role) }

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

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "Role:")
                RoleSelector(
                    selected = selectedRole,
                    onSelected = { role ->
                        selectedRole = role
                        onRoleChange(role)
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = onBlockRequest) {
                        Text(if (user.isBlocked) "Unblock user" else "Block user")
                    }
                    Button(onClick = onDeleteRequest) {
                        Text("Delete user")
                    }
                }

                if (message != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(message, color = MaterialTheme.colorScheme.primary)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun RoleSelector(selected: Role, onSelected: (Role) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Role.values().forEach { role ->
            Button(onClick = { onSelected(role) }, enabled = selected != role) {
                Text(role.name)
            }
        }
    }
}