package org.group1.transport.ui.screen.busstop.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import org.group1.transport.ui.compose.TopBar
import org.group1.transport.ui.theme.dimensions
import org.koin.androidx.compose.navigation.koinNavViewModel

@Composable
fun BusStopViewScreen(
    navController: NavHostController,
    model: BusStopViewModel = koinNavViewModel()
) {
    val state by model.state.collectAsStateWithLifecycle()
    var isFabExpanded by remember { mutableStateOf(false) }
    val canClear by remember {
        derivedStateOf { state.busstop.included.isNotEmpty() || state.busstop.excluded.isNotEmpty() }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(navController)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(MaterialTheme.dimensions.paddingSmall)
                .fillMaxSize()
                .clickable(
                    enabled = isFabExpanded,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    isFabExpanded = false
                }
        ) {
            BusStopName(
                modifier = Modifier.fillMaxWidth(),
                value = state.busstop.name,
            )

            BusStopItemsList(
                items = state.busstop.items,
                included = state.busstop.included,
                excluded = state.busstop.excluded,
                onInclude = model::include,
                onExclude = model::exclude,
                onReset = model::reset,
                modifier = Modifier.fillMaxWidth()
                    .padding(top = MaterialTheme.dimensions.paddingSmall)
            )
        }
    }
}
