package org.group1.transport.ui.screen.analytics.functions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.koin.androidx.compose.koinViewModel

@Composable
fun TransportTypeAnalyticsScreen(navController: NavHostController, viewModel: VehicleTypeAnalyticsViewModel = koinViewModel()) {
    val vehicleTypeData by viewModel.vehicleTypeData.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(
                navController,
                showRight = true,
                onRightArrowClick = {
                    navController.navigate("analytics")
                },
            )
        },
        bottomBar = {
            NavigationButtonBar(navController)
        },
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Screen Title
            Text(
                text = "Vehicle Type Popularity",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Vehicle Type",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.6f)
                )
                Text(
                    text = "Tickets Activated",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.4f)
                )
            }

            LazyColumn {
                items(vehicleTypeData) { data ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = data.vehicleType.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                            modifier = Modifier.weight(0.6f)
                        )
                        Text(
                            text = data.ticketCount.toString(),
                            modifier = Modifier.weight(0.4f)
                        )
                    }
                }
            }
        }
    }
}
