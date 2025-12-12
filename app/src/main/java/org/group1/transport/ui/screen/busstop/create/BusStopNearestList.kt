package org.group1.transport.ui.screen.busstop.create

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.group1.transport.db.BusStopEntity
import org.group1.transport.ui.compose.SwipeToDelete
import org.group1.transport.ui.theme.dimensions

@Composable
fun BusStopNearestList(
    allStops: List<BusStopEntity>,
    nearestStops: List<BusStopEntity>,
    onTap: (BusStopEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LazyColumn(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        state = listState
    ) {
        items(
            items = allStops,
            key = { it.id.toString() },
        ) { busstop ->
            Text(
                text = busstop.name,
                modifier = Modifier
                    .padding(MaterialTheme.dimensions.paddingSmall)
                    .fillMaxWidth()
                    .clickable(onClick = { onTap(busstop) })
                    .background(color = if (nearestStops.any { it.id == busstop.id }) Color.Green else Color.Transparent),
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
