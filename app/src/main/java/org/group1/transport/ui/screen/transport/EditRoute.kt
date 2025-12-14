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
import org.koin.androidx.compose.koinViewModel

@Composable
fun EditRoute(
    navController: NavController,
    routeId: Int,
    viewModel: EditRouteViewModel = koinViewModel()
) {
    val routeStopsDetails by viewModel.routeStopsDetails.collectAsState()
    val allBusStops by viewModel.allBusStops.collectAsState()
    var showAddBusStopDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var showResultDialog by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    LaunchedEffect(routeId) {
        viewModel.loadRoute(routeId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .padding(top = 50.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { showAddBusStopDialog = true }) {
                Text("Add Bus Stop")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = { showDeleteConfirmation = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete Route")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(routeStopsDetails) { details ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Stop ${details.routeBusStop.routeStopNumber}: ${details.busStopName}")
                    IconButton(onClick = {
                        viewModel.removeBusStop(details.routeBusStop)
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove Bus Stop")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showAddBusStopDialog = false
                viewModel.onDoneClicked { success ->
                    showResultDialog = if (success) {
                        Pair(true, "Changes saved successfully!")
                    } else {
                        Pair(false, "Failed to save some changes.")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Done")
        }
    }

    if (showAddBusStopDialog) {
        val lastSelectedBusStopId = routeStopsDetails.lastOrNull()?.routeBusStop?.busStopId
        val selectableBusStops = if (lastSelectedBusStopId != null) {
            allBusStops.filter { it.id != lastSelectedBusStopId }
        } else {
            allBusStops
        }

        AlertDialog(
            onDismissRequest = { showAddBusStopDialog = false },
            title = { Text("Select a Bus Stop to Add") },
            text = {
                LazyColumn {
                    items(selectableBusStops) { busStop ->
                        Text(busStop.name, modifier = Modifier
                            .fillMaxWidth()
                            .clickable { 
                                viewModel.addBusStop(routeId, busStop)
                                showAddBusStopDialog = false
                             }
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

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete Route") },
            text = { Text("Are you sure you want to delete this route?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteRoute(routeId) { success ->
                           if(success) {
                               showResultDialog = Pair(true, "Route deleted successfully.")
                               showDeleteConfirmation = false
                           } else {
                                showResultDialog = Pair(false, "Failed to delete route.")
                           }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    showResultDialog?.let { (success, message) ->
        AlertDialog(
            onDismissRequest = { showResultDialog = null },
            title = { Text(if (success) "Success" else "Error") },
            text = { Text(message) },
            confirmButton = {
                Button(onClick = { 
                    showResultDialog = null
                    if(success) navController.popBackStack()
                }) {
                    Text("OK")
                }
            }
        )
    }
}
