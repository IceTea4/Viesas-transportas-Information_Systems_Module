package org.group1.transport.ui.screen.busstops

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.group1.transport.db.BusStopEntity
import org.group1.transport.ui.compose.SwipeToDelete
import org.group1.transport.ui.theme.dimensions

@Composable
fun BusStopsList(
    busstops: List<BusStopEntity>,
    onTap: (BusStopEntity) -> Unit,
    onDelete: (BusStopEntity) -> Unit,
    canDelete: Boolean,
    listSate: LazyListState,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        state = listSate
    ) {
        items(
            items = busstops,
            key = { it.id.toString() },
        ) { busstop ->
            if (canDelete) {
                SwipeToDelete(
                    key = busstop.id.toString(),
                    onDelete = { onDelete(busstop) },
                    modifier = Modifier.fillMaxWidth()
                        .clickable(onClick = { onTap(busstop) })
                ) {
                    Text(
                        text = busstop.name,
                        modifier = Modifier
                            .padding(MaterialTheme.dimensions.paddingSmall),
                        //color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            } else {
                Text(
                    text = busstop.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = { onTap(busstop) })
                        .padding(MaterialTheme.dimensions.paddingSmall),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}
