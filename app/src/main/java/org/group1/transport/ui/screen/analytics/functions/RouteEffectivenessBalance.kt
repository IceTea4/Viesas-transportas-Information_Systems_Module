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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import kotlin.random.Random

data class RouteBalanceData(val routeNumber: Int, val balanceIndex: Int) {
    val effectivenessFlag: String = when (balanceIndex) {
        in 90..100 -> "Overloaded"
        in 50..89 -> "Well Balanced"
        else -> "Underloaded" // Includes 0-49%
    }

    val flagColor: Color = when (effectivenessFlag) {
        "Overloaded" -> Color(0xFFB71C1C)
        "Well Balanced" -> Color(0xFF1B5E20)
        else -> Color(0xFFF9A825)
    }
}

fun generateRouteBalanceData(): List<RouteBalanceData> {
    val routeData = mutableListOf<RouteBalanceData>()

    for (routeNum in 1..35) {
        // Assign a random balance index, biased toward 'Well Balanced'
        val balanceIndex = when (Random.nextInt(0, 5)) {
            0 -> Random.nextInt(90, 101)
            1 -> Random.nextInt(0, 50)
            else -> Random.nextInt(50, 90)
        }

        routeData.add(
            RouteBalanceData(
                routeNumber = routeNum,
                balanceIndex = balanceIndex
            )
        )
    }
    return routeData.sortedBy { it.routeNumber }
}

@Composable
fun RouteEffectivenessBalanceScreen(navController: NavHostController) {
    val routeBalanceData = generateRouteBalanceData()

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
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Route Effectiveness Balance (All 35 Routes)",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Route No.",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.2f)
                )
                Text(
                    text = "Balance (%)",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.3f)
                )
                Text(
                    text = "Status",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.5f)
                )
            }

            // --- TABLE ROWS ---
            LazyColumn {
                items(routeBalanceData) { data ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = data.routeNumber.toString(),
                            modifier = Modifier.weight(0.2f)
                        )
                        Text(
                            text = "${data.balanceIndex}%",
                            modifier = Modifier.weight(0.3f)
                        )
                        Text(
                            text = data.effectivenessFlag,
                            color = data.flagColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(0.5f)
                        )
                    }
                }
            }
        }
    }
}