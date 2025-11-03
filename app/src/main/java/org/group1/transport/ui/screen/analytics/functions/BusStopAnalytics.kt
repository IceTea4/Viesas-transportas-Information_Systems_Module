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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar

data class BusStopData(val name: String, val tickets: Int)

@Composable
fun BusStopAnalyticsScreen(navController: NavHostController) {
    // Placeholder Data
    val analyticsData = listOf(
        BusStopData("Laisvės alėja", 215),
        BusStopData("Kauno pilis", 188),
        BusStopData("Girstupio st.", 291),
        BusStopData("Žaliakalnio turgus", 104),
        BusStopData("Eigulių mikrorajonas", 230)
    )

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
                text = "Bus Stop Analytics: Tickets Sold",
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
                    text = "Bus Stop Name",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.7f)
                )
                Text(
                    text = "Tickets",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.3f)
                )
            }

            analyticsData.forEach { data ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = data.name,
                        modifier = Modifier.weight(0.7f)
                    )
                    Text(
                        text = data.tickets.toString(),
                        modifier = Modifier.weight(0.3f)
                    )
                }
            }
        }
    }
}