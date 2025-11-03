package org.group1.transport.ui.screen.analytics

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar

@Composable
fun AnalyticsScreen(navController: NavHostController, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(
                navController,
                showLeft = true,
                onLeftArrowClick = {
                    navController.navigate("route")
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
            Text(
                "Analytics Subsystem",
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    navController.navigate("analytics/BusStop")
                },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Bus Stop Analytics")
            }

            Button(
                onClick = {
                    // Need to replace "functions/PeakHours.kt" with the exact route string.
                    navController.navigate("analytics/PeakHours")
                },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Peak Hours Analysis")
            }

            Button(
                onClick = {
                    navController.navigate("analytics/RouteEffectivenessBalance")
                }
            ) {
                Text("Route Effectiveness Balance")
            }

            Button(
                onClick = {
                    navController.navigate("analytics/TransportType")
                }
            ) {
                Text("Transport Type Analytics")
            }

            Button(
                onClick = {
                    navController.navigate("analytics/TripList")
                }
            ) {
                Text("User Trip List")
            }
        }
    }
}