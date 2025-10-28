package org.group1.transport.ui.compose

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ConfirmationDialog(
    title: String,
    text: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    confirmText: String,
) {
    BaseDialog(
        title = title,
        onDismiss = onCancel,
        buttons = {
            CancelButton(onClick = onCancel)

            DialogButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                text = confirmText
            )
        },
        content = {
            Text(text = text)
        },
    )
}
