package org.group1.transport.ui.screen.transport

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import org.koin.androidx.compose.koinViewModel

@Composable
fun CheckRoute(
    navController: NavController,
    routeId: Int,
    viewModel: CheckRouteViewModel = koinViewModel()
) {
    val routeBusStops by viewModel.routeBusStops.collectAsState()

    LaunchedEffect(routeId) {
        viewModel.loadRoute(routeId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn {
            items(routeBusStops) { routeBusStop ->
                Text("Stop ${routeBusStop.routeStopNumber}: Bus Stop ID ${routeBusStop.busStopId}")
            }
        }
    }
}
