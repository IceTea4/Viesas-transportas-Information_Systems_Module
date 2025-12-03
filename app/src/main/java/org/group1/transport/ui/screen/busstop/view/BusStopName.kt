package org.group1.transport.ui.screen.busstop.view

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun BusStopName(
    name: String,
    address: String,
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Address: $address",
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "Coordinates: ($latitude, $longitude)",
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
