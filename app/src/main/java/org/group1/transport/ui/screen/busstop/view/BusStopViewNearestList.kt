package org.group1.transport.ui.screen.busstop.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.group1.transport.db.BusStopEntity
import org.group1.transport.ui.theme.dimensions

@Composable
fun BusStopViewNearestList(
    nearestStops: List<BusStopEntity>,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LazyColumn(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        state = listState
    ) {
        items(
            items = nearestStops,
            key = { it.id.toString() },
        ) { busstop ->
            Text(
                text = busstop.name,
                modifier = Modifier
                    .padding(MaterialTheme.dimensions.paddingSmall)
                    .fillMaxWidth(),
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
