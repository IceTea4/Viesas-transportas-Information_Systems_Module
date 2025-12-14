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
import org.group1.transport.db.BusStopEntity
import org.group1.transport.db.VehicleEntity
import org.koin.androidx.compose.koinViewModel

@Composable
fun NewRoute(
    navController: NavController,
    viewModel: NewRouteViewModel = koinViewModel()
) {
    val vehicles by viewModel.vehicles.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    var selectedVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    val selectedBusStops by viewModel.selectedBusStops.collectAsState()
    val allBusStops by viewModel.allBusStops.collectAsState()

    var showBusStopDialog by remember { mutableStateOf(false) }
    var showRemoveConfirmation by remember { mutableStateOf<BusStopEntity?>(null) }
    var showResultDialog by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var showAddBusStopDialog by remember { mutableStateOf(false) }


    Column(modifier = Modifier.padding(16.dp)) {
        // Vehicle selection dropdown
        Box {
            Button(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
                    .padding(top = 60.dp)
            ) {
                Text(selectedVehicle?.number ?: "Pasirinkite transporto priemonę")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                vehicles.filter { it.routeId == null }.forEach { vehicle ->
                    DropdownMenuItem(
                        text = { Text(text = vehicle.number) },
                        onClick = {
                            selectedVehicle = vehicle
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Add Bus Stop button
        Button(onClick = { showBusStopDialog = true }) {
            Text("Add Bus Stop")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Bus Stops list
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(selectedBusStops) { busStop ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = busStop.name)
                    IconButton(onClick = { showRemoveConfirmation = busStop }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove Bus Stop")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Done button
        Button(
            onClick = {
                selectedVehicle?.let { vehicle ->
                    if (selectedBusStops.size >= 2) {
                        viewModel.createRoute(vehicle, selectedBusStops)
//                        navController.popBackStack()
                    }
                }
//                showAddBusStopDialog = false

                viewModel.onDoneClicked { success ->
                    showResultDialog = if (success) {
                        Pair(true, "Changes saved successfully!")
                    } else {
                        Pair(false, "Failed to save some changes.")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedVehicle != null && selectedBusStops.size >= 2
        ) {
            Text("Done")
        }
    }

    // Bus Stop selection dialog
    if (showBusStopDialog) {
        val lastSelectedBusStopId = selectedBusStops.lastOrNull()?.id
        val selectableBusStops = if (lastSelectedBusStopId != null) {
            allBusStops.filter { it.id != lastSelectedBusStopId }
        } else {
            allBusStops
        }

        AlertDialog(
            onDismissRequest = { showBusStopDialog = false },
            title = { Text("Select a Bus Stop") },
            text = {
                LazyColumn {
                    items(selectableBusStops) { busStop ->
                        Text(busStop.name, modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.addBusStop(busStop) }
                            .padding(16.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showBusStopDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    // Remove confirmation dialog
    showRemoveConfirmation?.let { busStop ->
        AlertDialog(
            onDismissRequest = { showRemoveConfirmation = null },
            title = { Text("Remove Bus Stop") },
            text = { Text("Are you sure you want to remove ${busStop.name}?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.removeBusStop(busStop)
                    showRemoveConfirmation = null
                }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                Button(onClick = { showRemoveConfirmation = null }) {
                    Text("No")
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
