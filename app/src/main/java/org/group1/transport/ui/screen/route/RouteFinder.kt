package org.group1.transport.ui.screen.route

import android.text.Layout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.ui.Alignment
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.group1.transport.ui.screen.support.view.SupportIconsRow

@Composable
fun RouteFinder(navController: NavHostController) {
    var expanded1 by remember { mutableStateOf(false) }
    var expanded2 by remember { mutableStateOf(false) }
    var t1 by remember { mutableStateOf("Pasirinkite stotelę") }
    var t2 by remember { mutableStateOf("Pasirinkite stotelę") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Center content
        Column(
            modifier = Modifier.align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 🔹 First dropdown (own Box)
            Box {
                Button(
                    onClick = { expanded1 = !expanded1 },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(t1)
                }

                DropdownMenu(
                    expanded = expanded1,
                    onDismissRequest = { expanded1 = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DropdownMenuItem(
                        text = { Text("Stotelė A") },
                        onClick = {
                            t1 = "Stotelė A"
                            expanded1 = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Stotelė B") },
                        onClick = {
                            t1 = "Stotelė B"
                            expanded1 = false
                        }
                    )
                }
            }

            // 🔹 Second dropdown (own Box)
            Box {
                Button(
                    onClick = { expanded2 = !expanded2 },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(t2)
                }

                DropdownMenu(
                    expanded = expanded2,
                    onDismissRequest = { expanded2 = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DropdownMenuItem(
                        text = { Text("Stotelė A") },
                        onClick = {
                            t2 = "Stotelė A"
                            expanded2 = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Stotelė B") },
                        onClick = {
                            t2 = "Stotelė B"
                            expanded2 = false
                        }
                    )
                }
            }
        }

        // ✅ Third button at the bottom
        Button(
            onClick = { /* Do something */ },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Text("Rasti maršrutą")
        }
    }
}
