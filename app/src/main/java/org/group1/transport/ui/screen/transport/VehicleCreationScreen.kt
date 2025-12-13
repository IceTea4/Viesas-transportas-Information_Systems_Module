package org.group1.transport.ui.screen.transport

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.group1.transport.db.VehicleDao
import org.group1.transport.db.VehicleEntity
import org.group1.transport.db.VehicleType
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VehicleCreationViewModel(private val vehicleDao: VehicleDao) : ViewModel() {

    private val _isDuplicateNumber = MutableStateFlow(false)
    val isDuplicateNumber = _isDuplicateNumber.asStateFlow()

    fun validateNumber(number: String) {
        viewModelScope.launch {
            _isDuplicateNumber.value = vehicleDao.getByNumber(number) != null
        }
    }

    fun createVehicle(number: String, year: Date, seats: Int, standingSpots: Int, type: VehicleType) {
        viewModelScope.launch {
            val newVehicle = VehicleEntity(
                number = number,
                year = year,
                seats = seats,
                standingSpots = standingSpots,
                type = type
            )
            vehicleDao.insert(newVehicle)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleCreationScreen(navController: NavController, viewModel: VehicleCreationViewModel = koinViewModel()) {
    var number by remember { mutableStateOf("") }
    var seats by remember { mutableStateOf("") }
    var standingSpots by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var vehicleType by remember { mutableStateOf(VehicleType.BUS) }
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    val isDuplicateNumber by viewModel.isDuplicateNumber.collectAsState()

    Column(modifier = Modifier.padding(16.dp)
        .padding(top = 50.dp)) {
        OutlinedTextField(
            value = number,
            onValueChange = { 
                number = it 
                viewModel.validateNumber(it)
            },
            label = { Text("Vehicle Number") },
            isError = isDuplicateNumber,
            supportingText = { if (isDuplicateNumber) Text("Vehicle with this number already exists") else null },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = seats,
            onValueChange = { seats = it },
            label = { Text("Number of Seats") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = standingSpots,
            onValueChange = { standingSpots = it },
            label = { Text("Standing Spots") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { showDatePicker = true }) {
                Text(text = "Select Date")
            }
            Spacer(Modifier.width(16.dp))
            Text(
                datePickerState.selectedDateMillis?.let {
                    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    sdf.format(Date(it))
                } ?: "No date selected"
            )
        }
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = { Button(onClick = { showDatePicker = false }) { Text("OK") } }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = vehicleType.name,
                onValueChange = { },
                label = { Text("Vehicle Type") },
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                VehicleType.values().forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type.name) },
                        onClick = {
                            vehicleType = type
                            expanded = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                val year = datePickerState.selectedDateMillis?.let { Date(it) } ?: Date()
                viewModel.createVehicle(number, year, seats.toInt(), standingSpots.toInt(), vehicleType)
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = number.isNotBlank() && seats.isNotBlank() && seats.isDigitsOnly()
                    && standingSpots.isNotBlank() && standingSpots.isDigitsOnly() && !isDuplicateNumber
        ) {
            Text("Done")
        }
    }
}
