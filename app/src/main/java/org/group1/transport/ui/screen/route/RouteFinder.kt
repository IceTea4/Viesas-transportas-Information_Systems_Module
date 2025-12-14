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
            // First dropdown
            Box(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { expanded1 = !expanded1 },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(selectedStop1?.name ?: "Choose the first stop")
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
                                    viewModel.clearAltRouteInfo()
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Second dropdown
            Box(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { expanded2 = !expanded2 },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(selectedStop2?.name ?: "Choose the last stop")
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
                                    viewModel.clearAltRouteInfo()
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                when (val result = routeResult) {
                    is RouteSearchResult.Found -> {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                result.journey.legs.forEachIndexed { index, leg ->
                                    Text("${index + 1}. Travel with ${leg.vehicle.type} ${leg.vehicle.number} from ${leg.startStop.name} to ${leg.endStop.name}")
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Total distance: ${
                                        String.format(
                                            "%.2f",
                                            result.journey.totalDistance
                                        )
                                    } km"
                                )
                                val minutes =
                                    TimeUnit.MILLISECONDS.toMinutes(result.journey.totalTime)
                                val seconds =
                                    TimeUnit.MILLISECONDS.toSeconds(result.journey.totalTime) % 60
                                Text("Total travel time: $minutes min $seconds s")
                            }
                        }
                    }

                    is RouteSearchResult.NotFound -> {
                        if (selectedStop1 != null && selectedStop2 != null) {
                            Text("No route found between the selected stops.")
                        }
                    }

                    is RouteSearchResult.FoundList -> Unit
                    null -> {}
                }

                when (val altResult = alternativeRoutes) {
                    is RouteSearchResult.FoundList -> {
                        Column {
                            Text("Alternative routes:", modifier = Modifier.padding(bottom = 8.dp))

                            altResult.journeys.forEachIndexed { routeIndex, journey ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Option ${routeIndex + 1}")

                                        journey.legs.forEachIndexed { index, leg ->
                                            Text("${index + 1}. Travel with ${leg.vehicle.type} ${leg.vehicle.number} from ${leg.startStop.name} to ${leg.endStop.name}")
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Total distance: ${
                                                String.format(
                                                    "%.2f",
                                                    journey.totalDistance
                                                )
                                            } km"
                                        )
                                        val minutes =
                                            TimeUnit.MILLISECONDS.toMinutes(journey.totalTime)
                                        val seconds =
                                            TimeUnit.MILLISECONDS.toSeconds(journey.totalTime) % 60
                                        Text("Total travel time: $minutes min $seconds s")
                                    }
                                }
                            }
                        }
                    }

                    is RouteSearchResult.NotFound -> {
                        if (selectedStop1 != null && selectedStop2 != null) {
                            Text("No alternative routes found.")
                        }
                    }

                    is RouteSearchResult.Found -> { /* optional: show single */
                    }

                    null -> {}
                }

                Spacer(modifier = Modifier.weight(1f))
            }

            // Third button at the bottom
            Button(
                onClick = {
                    selectedStop1?.let { start ->
                        selectedStop2?.let { end ->
                            viewModel.findFastestRoute(start, end)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(),
                enabled = selectedStop1 != null && selectedStop2 != null
            ) {
                Text("Find route")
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
