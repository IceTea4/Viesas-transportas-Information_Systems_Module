package org.group1.transport.ui.screen.route

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.group1.transport.db.BusStopEntity
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.group1.transport.ui.screen.support.view.SupportIconsRow
import org.koin.androidx.compose.koinViewModel
import java.util.concurrent.TimeUnit

@Composable
fun RouteFinder(
    navController: NavHostController,
    viewModel: RouteFinderViewModel = koinViewModel()
) {
    val busStops by viewModel.busStops.collectAsState()
    var expanded1 by remember { mutableStateOf(false) }
    var expanded2 by remember { mutableStateOf(false) }
    var selectedStop1 by remember { mutableStateOf<BusStopEntity?>(null) }
    var selectedStop2 by remember { mutableStateOf<BusStopEntity?>(null) }
    val routeResult by viewModel.routeResult.collectAsState()
    val alternativeRoutes by viewModel.alternativeRoutes.collectAsState()

    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                TopBar(
                    navController,
                    showLeft = true,
                    onLeftArrowClick = { navController.popBackStack() }
                )
                SupportIconsRow(navController)
            }
        },
        bottomBar = {
            NavigationButtonBar(navController)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                // First dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { expanded1 = !expanded1 },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedStop1?.name ?: "Pasirinkite stotelę")
                    }

                    DropdownMenu(
                        expanded = expanded1,
                        onDismissRequest = { expanded1 = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        busStops.forEach { stop ->
                            if (stop != selectedStop2) {
                                DropdownMenuItem(
                                    text = { Text(stop.name) },
                                    onClick = {
                                        selectedStop1 = stop
                                        expanded1 = false
                                        viewModel.clearFastestRouteInfo()
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { expanded2 = !expanded2 },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedStop2?.name ?: "Pasirinkite stotelę")
                    }

                    DropdownMenu(
                        expanded = expanded2,
                        onDismissRequest = { expanded2 = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        busStops.forEach { stop ->
                            if (stop != selectedStop1) {
                                DropdownMenuItem(
                                    text = { Text(stop.name) },
                                    onClick = {
                                        selectedStop2 = stop
                                        expanded2 = false
                                        viewModel.clearFastestRouteInfo()
                                        viewModel.clearAlternativeRoutes()
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                when (val result = routeResult) {
                    is RouteSearchResult.Direct -> {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Tiesioginis maršrutas:")
                                Text("Transporto priemonės tipas: ${result.info.vehicle.type}")
                                Text("Transporto priemonės numeris: ${result.info.vehicle.number}")
                                Text(
                                    "Atstumas: ${
                                        String.format(
                                            "%.2f",
                                            result.info.totalDistance
                                        )
                                    } km"
                                )
                                val minutes = TimeUnit.MILLISECONDS.toMinutes(result.info.totalTime)
                                val seconds =
                                    TimeUnit.MILLISECONDS.toSeconds(result.info.totalTime) % 60
                                Text("Kelionės laikas: $minutes min $seconds s")
                            }
                        }
                    }

                    is RouteSearchResult.Transfer -> {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Maršrutas su persėdimu:")
                                Text("1. Važiuokite su ${result.info.vehicle1.type} ${result.info.vehicle1.number} iki stotelės ${result.info.transferStop.name}")
                                Text("2. Persėskite į ${result.info.vehicle2.type} ${result.info.vehicle2.number}")
                                Text(
                                    "Visas atstumas: ${
                                        String.format(
                                            "%.2f",
                                            result.info.totalDistance
                                        )
                                    } km"
                                )
                                val minutes = TimeUnit.MILLISECONDS.toMinutes(result.info.totalTime)
                                val seconds =
                                    TimeUnit.MILLISECONDS.toSeconds(result.info.totalTime) % 60
                                Text("Visas kelionės laikas: $minutes min $seconds s")
                            }
                        }
                    }

                    is RouteSearchResult.NotFound -> {
                        if (selectedStop1 != null && selectedStop2 != null) {
                            Text("Tiesioginio maršruto arba maršruto su vienu persėdimu nerasta.")
                        }
                    }

                    null -> Unit
                }

                if (alternativeRoutes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Alternative routes:")
                    Spacer(modifier = Modifier.height(8.dp))

                    alternativeRoutes.forEach { opt ->
                        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(opt.toString())
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = {
                    selectedStop1?.let { start ->
                        selectedStop2?.let { end ->
                            viewModel.findFastestRoute(start, end)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedStop1 != null && selectedStop2 != null
            ) {
                Text("Rasti maršrutą")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    selectedStop1?.let { start ->
                        selectedStop2?.let { end ->
                            viewModel.findAlternativeRoutes(start, end)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedStop1 != null && selectedStop2 != null
            ) {
                Text("Find alternative routes")
            }
        }
    }
}
