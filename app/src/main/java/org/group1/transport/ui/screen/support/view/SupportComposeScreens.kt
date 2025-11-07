package org.group1.transport.ui.screen.support.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SupportSettingScreen() {
    var enabled by remember { mutableStateOf(true) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Enable Notifications")
        Spacer(modifier = Modifier.height(8.dp))
        Switch(checked = enabled, onCheckedChange = { enabled = it })
    }
}

@Composable
fun SupportNotificationsScreen() {
    // Simple list placeholder
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(20) { idx ->
            Text(text = "Notification #${idx + 1}", modifier = Modifier.padding(8.dp))
            Divider(thickness = 1.dp)
        }
    }
}

@Composable
fun SupportOperatorScreen() {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth(), maxLines = 5)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { /* send logic placeholder */ }) {
            Text("Send")
        }
    }
}

@Composable
fun SupportHelpChatScreen() {
    var text by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize()) {
        // placeholder chat list
        LazyColumn(modifier = Modifier.weight(1f).padding(8.dp)) {
            items(10) { idx ->
                Text(text = "Bot: This is message #${idx + 1}", modifier = Modifier.padding(8.dp))
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.weight(1f), label = { Text("Type a message") })
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { /* send */ }) { Text("Send") }
        }
    }
}
