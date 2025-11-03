package org.group1.transport.ui.screen.analytics.functions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

data class TripData(val routeNumber: Int, val activationDateTime: LocalDateTime)

fun generateTripData(): List<TripData> {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    val now = LocalDateTime.now()
    val tripList = mutableListOf<TripData>()

    for (i in 0 until 50) {
        val pastTime = now.minusMinutes((i * 230).toLong())

        tripList.add(
            TripData(
                routeNumber = Random.nextInt(1, 36), // Random number from 1 to 35
                activationDateTime = pastTime
            )
        )
    }
    // Sort the list by newest date first
    return tripList.sortedByDescending { it.activationDateTime }
}


@Composable
fun UserTripListScreen(navController: NavHostController) {
    val tripData = generateTripData()
    val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    val userName = "User's Adrijus trip list"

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
                text = "User Trip List",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
            )

            Text(
                text = "User: $userName (50 Most Recent Trips)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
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
                    modifier = Modifier.weight(0.3f)
                )
                Text(
                    text = "Date and Time Activated",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.7f)
                )
            }

            LazyColumn {
                items(tripData) { trip ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = trip.routeNumber.toString(),
                            modifier = Modifier.weight(0.3f)
                        )
                        Text(
                            text = trip.activationDateTime.format(dateTimeFormatter),
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}