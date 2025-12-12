package org.group1.transport.ui.screen.busstop.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import org.group1.transport.ui.compose.TopBar
import org.group1.transport.ui.theme.dimensions
import org.koin.androidx.compose.navigation.koinNavViewModel

@Composable
fun BusStopViewScreen(
    navController: NavHostController,
    model: BusStopViewModel = koinNavViewModel()
) {
    val state by model.state.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(navController)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(MaterialTheme.dimensions.paddingSmall)
                .fillMaxSize()
        ) {
            BusStopName(
                modifier = Modifier.fillMaxWidth(),
                name = state.busstop.name,
                address = state.busstop.address,
                latitude = state.busstop.latitude,
                longitude = state.busstop.longitude
            )

            BusStopViewNearestList(
                nearestStops = state.nearestStops,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
