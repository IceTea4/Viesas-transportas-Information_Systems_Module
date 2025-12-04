package org.group1.transport.ui.screen.analytics.functions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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

data class PeakHoursData(val timeInterval: String, val tickets: Int)

@Composable
fun PeakHoursScreen(navController: NavHostController, viewModel: PeakHoursViewModel = koinViewModel()) {
    val peakHoursData by viewModel.peakHoursData.collectAsState()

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
                text = "Peak Hours Analysis: Top 10 Intervals",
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
                    text = "Hour Interval",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.6f) // 60% width
                )
                Text(
                    text = "Tickets Activated",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.4f) // 40% width
                )
            }

            peakHoursData.forEach { data ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = data.timeInterval,
                        modifier = Modifier.weight(0.6f)
                    )
                    Text(
                        text = data.tickets.toString(),
                        modifier = Modifier.weight(0.4f)
                    )
                }
            }
        }
    }
}
