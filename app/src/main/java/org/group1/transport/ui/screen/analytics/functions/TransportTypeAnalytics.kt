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

data class TransportTypeData(val typeName: String, val tickets: Int)

@Composable
fun TransportTypeAnalyticsScreen(navController: NavHostController) {
    val transportData = listOf(
        TransportTypeData("Autobusas", 6500),
        TransportTypeData("Troleibusas", 8200),
        TransportTypeData("Ilgasis autobusas", 3100),
        TransportTypeData("Mikroautobusas", 1250),
        TransportTypeData("Greitasis autobusas", 5400)
    ).sortedByDescending { it.tickets }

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
            Text(
                text = "Transport Type Analytics: Ticket Sales",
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
                    text = "Transport Type",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.6f) // 60% width
                )
                Text(
                    text = "Tickets Purchased",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.4f) // 40% width
                )
            }

            transportData.forEach { data ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = data.typeName,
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