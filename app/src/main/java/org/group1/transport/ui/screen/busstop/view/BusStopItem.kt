package org.group1.transport.ui.screen.busstop.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import org.group1.transport.ui.compose.SwipeToDelete
import org.group1.transport.ui.theme.dimensions

@Composable
fun LazyItemScope.BusStopItem(
    item: String,
    onInclude: () -> Unit,
    onExclude: () -> Unit,
    modifier: Modifier = Modifier
) {
    SwipeToDelete(
        key = item,
        onDelete = onExclude,
        modifier = modifier
            .fillMaxWidth()
            .animateItem()
            .clickable(onClick = onInclude)
    ) {
        Text(
            modifier = Modifier
                .padding(MaterialTheme.dimensions.paddingSmall),
            text = item,
            //color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
fun LazyItemScope.BusStopIncludedItem(
    item: String,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    SwipeToDelete(
        key = item,
        onDelete = onReset,
        modifier = modifier
            .fillMaxWidth()
            .animateItem()
    ) {
        Text(
            modifier = Modifier
                .padding(MaterialTheme.dimensions.paddingSmall),
            text = item,
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
fun LazyItemScope.BusStopExcludedItem(
    item: String,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    SwipeToDelete(
        key = item,
        onDelete = onReset,
        modifier = modifier
            .fillMaxWidth()
            .animateItem()
    ) {
        Text(
            modifier = Modifier
                .padding(MaterialTheme.dimensions.paddingSmall),
            text = item,
            color = MaterialTheme.colorScheme.tertiary,
            style = MaterialTheme.typography.titleMedium.copy(textDecoration = TextDecoration.LineThrough),
        )
    }
}
