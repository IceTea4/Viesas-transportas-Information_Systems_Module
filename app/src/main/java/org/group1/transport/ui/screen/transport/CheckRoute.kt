package org.group1.transport.ui.screen.transport

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import org.koin.androidx.compose.koinViewModel
import java.util.concurrent.TimeUnit

@Composable
fun CheckRoute(
    navController: NavController,
    routeId: Int,
    viewModel: CheckRouteViewModel = koinViewModel()
) {
    val routeStopsDetails by viewModel.routeStopsDetails.collectAsState()
    val startStop by viewModel.startStop.collectAsState()
    val endStop by viewModel.endStop.collectAsState()
    val totalDistance by viewModel.totalDistance.collectAsState()
    val totalDuration by viewModel.totalDuration.collectAsState()

    LaunchedEffect(routeId) {
        viewModel.loadRoute(routeId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .padding(top= 50.dp)
    ) {
        startStop?.let { Text("Start: $it") }
        endStop?.let { Text("End: $it") }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(routeStopsDetails) { details ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Stop ${details.routeStopNumber}: ${details.busStopName}")
                        if (details.distanceToNext > 0) {
                            Text("  Distance to next stop: ${String.format("%.2f", details.distanceToNext)} km")
                            val timeToNext = details.timeToNext
                            val minutes = TimeUnit.MILLISECONDS.toMinutes(timeToNext)
                            val seconds = TimeUnit.MILLISECONDS.toSeconds(timeToNext) % 60
                            Text("  Time to next stop: $minutes min $seconds s")
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(totalDuration)
        val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(totalDuration) % 60
        Text("Total distance: ${String.format("%.2f", totalDistance)} km")
        Text("Total duration: $totalMinutes min $totalSeconds s")
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Done")
        }
    }
}
