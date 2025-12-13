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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteEffectivenessBalanceScreen(navController: NavHostController, viewModel: RouteEffectivenessBalanceViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopBar(navController, showRight = true, onRightArrowClick = { navController.navigate("analytics") }) },
        bottomBar = { NavigationButtonBar(navController) },
    ) { innerPadding ->

        Column(
            modifier = Modifier.padding(innerPadding).padding(16.dp)
        ) {
            Text("Route Effectiveness Balance", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showStartDatePicker = true }, modifier = Modifier.weight(1f)) {
                    Text(uiState.startDate?.let { SimpleDateFormat("yyyy.MM.dd", Locale.getDefault()).format(it) } ?: "Select Start Date")
                }
                Button(onClick = { showEndDatePicker = true }, modifier = Modifier.weight(1f)) {
                    Text(uiState.endDate?.let { SimpleDateFormat("yyyy.MM.dd", Locale.getDefault()).format(it) } ?: "Select End Date")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.calculateEffectiveness() },
                enabled = uiState.startDate != null && uiState.endDate != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Calculate")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Calculating...", style = MaterialTheme.typography.bodyLarge)
                }
            } else if (uiState.hasCalculated && uiState.results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("There is no data for the selected time interval.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Route", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.4f))
                            Text("Balance", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.2f))
                            Text("Tickets", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.2f))
                            Text("Capacity", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.2f))
                        }
                    }
                    items(uiState.results) { data ->
                        val color = if (data.isOverloaded) MaterialTheme.colorScheme.error else Color.Unspecified
                        Card(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(data.routeName, modifier = Modifier.weight(0.4f), color = color)
                                Text(String.format("%.2f%%", data.balanceIndicator), modifier = Modifier.weight(0.2f), color = color)
                                Text(data.ticketCount.toString(), modifier = Modifier.weight(0.2f), color = color)
                                Text(data.totalCapacity.toString(), modifier = Modifier.weight(0.2f), color = color)
                            }
                        }
                    }
                }
            }
        }

        if (showStartDatePicker) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showStartDatePicker = false },
                confirmButton = {
                    TextButton(onClick = { 
                        datePickerState.selectedDateMillis?.let { viewModel.onStartDateSelected(Date(it)) }
                        showStartDatePicker = false 
                    }) { Text("OK") }
                },
                dismissButton = { TextButton(onClick = { showStartDatePicker = false }) { Text("Cancel") } }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        if (showEndDatePicker) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showEndDatePicker = false },
                confirmButton = {
                    TextButton(onClick = { 
                        datePickerState.selectedDateMillis?.let { viewModel.onEndDateSelected(Date(it)) }
                        showEndDatePicker = false 
                    }) { Text("OK") }
                },
                dismissButton = { TextButton(onClick = { showEndDatePicker = false }) { Text("Cancel") } }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}
