package org.group1.transport.ui.screen.transport

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import org.koin.androidx.compose.koinViewModel

@Composable
fun EditRoute(
    navController: NavController,
    routeId: Int,
    viewModel: EditRouteViewModel = koinViewModel()
) {
    val routeBusStops by viewModel.routeBusStops.collectAsState()
    val allBusStops by viewModel.allBusStops.collectAsState()
    var showAddBusStopDialog by remember { mutableStateOf(false) }

    LaunchedEffect(routeId) {
        viewModel.loadRoute(routeId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(onClick = { showAddBusStopDialog = true }) {
            Text("Add Bus Stop")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(routeBusStops) { routeBusStop ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Stop ${routeBusStop.routeStopNumber}: Bus Stop ID ${routeBusStop.busStopId}")
                    IconButton(onClick = { viewModel.removeBusStop(routeBusStop) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove Bus Stop")
                    }
                }
            }
        }
    }

    if (showAddBusStopDialog) {
        AlertDialog(
            onDismissRequest = { showAddBusStopDialog = false },
            title = { Text("Select a Bus Stop to Add") },
            text = {
                LazyColumn {
                    items(allBusStops) { busStop ->
                        Text(busStop.name, modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.addBusStop(routeId, busStop) }
                            .padding(16.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showAddBusStopDialog = false }) {
                    Text("Done")
                }
            }
        )
    }
}
