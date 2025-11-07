package org.group1.transport.ui.screen.busstop.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.group1.transport.R
import org.group1.transport.ui.compose.TitledDivider
import org.group1.transport.ui.theme.dimensions

@Composable
fun BusStopItemsList(
    items: List<String>,
    included: List<String>,
    excluded: List<String>,
    onInclude: (String) -> Unit,
    onExclude: (String) -> Unit,
    onReset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state = rememberLazyListState()

    LazyColumn (
        modifier = modifier,
        state = state
    ) {
        items(items = items - included - excluded, key = {it}) { item ->
            BusStopItem(
                item = item,
                onInclude = { onInclude(item) },
                onExclude = { onExclude(item) }
            )
        }

        if (included.isNotEmpty()) {
            stickyHeader {
                TitledDivider(
                    modifier = Modifier.fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(top = MaterialTheme.dimensions.paddingSmall)
                        .animateItem()
                ) {
                    Text(
                        color = MaterialTheme.colorScheme.secondary,
                        text = stringResource(R.string.included_items),
                        modifier = Modifier
                            .padding(horizontal = MaterialTheme.dimensions.paddingSmall)
                    )
                }
            }

            items(items = included, key = {it}) { item ->
                BusStopIncludedItem(
                    item = item,
                    onReset = { onReset(item) },
                )
            }
        }

        if (excluded.isNotEmpty()) {
            stickyHeader {
                TitledDivider(
                    modifier = Modifier.fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(top = MaterialTheme.dimensions.paddingSmall)
                        .animateItem()
                ) {
                    Text(
                        color = MaterialTheme.colorScheme.tertiary,
                        text = stringResource(R.string.excluded_items),
                        modifier = Modifier
                            .padding(horizontal = MaterialTheme.dimensions.paddingSmall)
                    )
                }
            }

            items(items = excluded, key = {it}) { item ->
                BusStopExcludedItem(
                    item = item,
                    onReset = { onReset(item) },
                )
            }
        }
    }
}
