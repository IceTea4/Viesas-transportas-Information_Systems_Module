package org.group1.transport.ui.screen.transport

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun NewRoute(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = {
                // Guest access does not require credentials
//                navController.navigate("giveRoute")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("stotele A")
        }
        Button(
            onClick = {
                // Guest access does not require credentials
        //                navController.navigate("giveRoute")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("stotele A")
        }
        Button(
            onClick = {
                // Guest access does not require credentials
            //                navController.navigate("giveRoute")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("stotele A")
        }
    }
}
