package org.group1.transport.ui.compose

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import org.group1.transport.ui.theme.dimensions

@Composable
fun FloatingButton(
    imageVector: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit
) {
    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = Modifier.size(MaterialTheme.dimensions.floatingButtonSize)
        )
    }
}

@Composable
fun FloatingAdd(
    onClick: () -> Unit
) {
    FloatingButton(
        onClick = onClick,
        imageVector = Icons.Default.Add,
        contentDescription = "Add",
    )
}

@Composable
fun FloatingClear(
    onClick: () -> Unit,
) {
    FloatingButton(
        onClick = onClick,
        imageVector = Icons.Filled.Close,
        contentDescription = "Clear",
    )
}

@Composable
fun FloatingEdit(
    onClick: () -> Unit
) {
    FloatingButton(
        onClick = onClick,
        imageVector = Icons.Outlined.Edit,
        contentDescription = "Edit",
    )
}

@Composable
fun FloatingSave(
    onClick: () -> Unit
) {
    FloatingButton(
        onClick = onClick,
        imageVector = Icons.Default.Done,
        contentDescription = "Save",
    )
}
