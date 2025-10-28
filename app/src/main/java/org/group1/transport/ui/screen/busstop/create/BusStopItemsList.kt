package org.group1.transport.ui.screen.busstop.create

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.group1.transport.ui.compose.SwipeToDelete
import org.group1.transport.ui.theme.dimensions

@Composable
fun BusStopItemsList(
    items: List<String>,
    included: List<String>,
    onDelete: (String) -> Unit,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state = rememberLazyListState()

    LazyColumn (
        modifier = modifier,
        state = state
    ) {
        items(items = items - included, key = {it}) { item ->
            SwipeToDelete(
                key = item,
                onDelete = { onDelete(item) },
                modifier = Modifier.fillMaxWidth()
                    .clickable(onClick = { onClick(item) })
                    .animateItem()
                ) {
                Text(
                    modifier = Modifier
                        .padding(MaterialTheme.dimensions.paddingSmall),
                    text = item,
                    //color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        items(items = included, key = { it }) { item ->
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(MaterialTheme.dimensions.paddingSmall)
                    .animateItem(),
                text = item,
                //color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
