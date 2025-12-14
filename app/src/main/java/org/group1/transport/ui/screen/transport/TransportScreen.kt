package org.group1.transport.ui.screen.transport

import android.text.Layout
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.group1.transport.db.UserDao
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.group1.transport.ui.screen.support.view.SupportIconsRow
import org.group1.transport.ui.screen.users.UserAdminViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun TransportScreen(
    navController: NavHostController,
    viewModel: TransportViewModel = koinViewModel()
) {
    val vehiclesWithRoutes by viewModel.vehiclesWithRoutes.collectAsState()

    val vm: UserAdminViewModel = koinViewModel()
    val ui by vm.ui.collectAsState()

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
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            if (ui.isAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    FloatingActionButton(modifier = Modifier.width(150.dp)
                        , onClick = { navController.navigate("giveRoute") }) {
//                    Icon(Icons.Default.Add, contentDescription = "Create New Route")
                        Text("New Route")
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    FloatingActionButton(modifier = Modifier.width(150.dp),
                        onClick = { navController.navigate("VehicleCreationScreen") }) {
//                    Icon(Icons.Default.Add, contentDescription = "Add New Vehicle")
                        Text("New Vehicle")
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .padding(bottom = 70.dp)
                .fillMaxSize()
        ) {
            items(vehiclesWithRoutes) { vehicle ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { navController.navigate("check_route/${vehicle.routeId}") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(vehicle.number)
                    }
                    if (ui.isAdmin) {
                        IconButton(onClick = { navController.navigate("edit_route/${vehicle.routeId}") }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Route")
                        }
                    }
                }
            }
        }
    }
}
