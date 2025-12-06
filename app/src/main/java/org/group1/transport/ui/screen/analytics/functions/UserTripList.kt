package org.group1.transport.ui.screen.analytics.functions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun UserTripListScreen(navController: NavHostController, viewModel: UserTripListViewModel = koinViewModel()) {
    val filteredTrips by viewModel.filteredTrips.collectAsState(initial = emptyList())
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsState()
    val startDate by viewModel.startDateFilter.collectAsState()
    val endDate by viewModel.endDateFilter.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(
                navController,
                showRight = true,
                onRightArrowClick = { navController.navigate("analytics") },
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
                text = "My Trips",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Date Filter Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = startDate,
                    onValueChange = viewModel::onStartDateChanged,
                    label = { Text("From") },
                    placeholder = { Text("yyyy.MM.dd") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = endDate,
                    onValueChange = viewModel::onEndDateChanged,
                    label = { Text("To") },
                    placeholder = { Text("yyyy.MM.dd") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!isUserLoggedIn) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Please log in to see your trips.", style = MaterialTheme.typography.bodyLarge)
                }
            } else if (filteredTrips.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "You have no trips in this date range.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredTrips) { trip ->
                        Card(modifier = Modifier.padding(vertical = 8.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                                Text("Date: ${sdf.format(trip.creationDate)}", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("From: ${trip.startAddress}")
                                Text("To: ${trip.endAddress}")
                                Text("Departure: ${trip.departureTime}")
                                Text("Arrival: ${trip.arrivalTime}")
                                Text("Duration: ${trip.duration} minutes")
                            }
                        }
                    }
                }
            }
        }
    }
}
