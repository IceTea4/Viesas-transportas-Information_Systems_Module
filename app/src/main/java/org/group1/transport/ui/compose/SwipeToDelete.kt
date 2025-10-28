package org.group1.transport.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.group1.transport.lang.then

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDelete(
    key: Any,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null,
    onSubmit: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    var canSwipe by remember { mutableStateOf(false) }

    val swipeState = rememberSwipeBoxState(
        key = key,
        confirmValueChange = { value ->
            canSwipe.then {
                if (value == SwipeToDismissBoxValue.EndToStart) {
                    onDelete?.invoke()
                } else {
                    onSubmit?.invoke()
                }
            }
            false
        }
    )

    val backgroundColor = when {
        swipeState.targetValue == SwipeToDismissBoxValue.EndToStart ->
            MaterialTheme.colorScheme.error.copy(alpha = swipeState.progress)
        swipeState.targetValue == SwipeToDismissBoxValue.StartToEnd ->
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = swipeState.progress)
        else -> Color.Transparent
    }

    canSwipe = swipeState.progress > 0.25f && swipeState.progress < 1.0f

    SwipeToDismissBox(
        state = swipeState,
        enableDismissFromStartToEnd = onSubmit != null,
        enableDismissFromEndToStart = onDelete != null,
        backgroundContent = {},
        modifier = modifier
            .background(color = backgroundColor),
        content = content
    )
}
