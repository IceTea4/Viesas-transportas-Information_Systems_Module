package org.group1.transport.ui.screen.busstops

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import org.group1.transport.R
import org.group1.transport.db.BusStopEntity
import org.group1.transport.lang.otherwise
import org.group1.transport.lang.then
import org.group1.transport.ui.compose.ConfirmationDialog
import org.group1.transport.ui.compose.FloatingAdd
import org.group1.transport.ui.compose.NavigationButtonBar
import org.group1.transport.ui.compose.TopBar
import org.group1.transport.ui.theme.dimensions
import org.koin.androidx.compose.koinViewModel

@Composable
fun BusStopsScreen(
    navController: NavHostController,
    model: BusStopsModel = koinViewModel()
) {
    val state by model.state.collectAsStateWithLifecycle()
    var busstopToDelete by remember { mutableStateOf<BusStopEntity?>(null) }
    val focusManager = LocalFocusManager.current
    val activity = LocalActivity.current
    val listState = rememberLazyListState()

    Scaffold(modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(navController)
        },
        bottomBar = {
            NavigationButtonBar(navController)
        },
        floatingActionButton = {
            FloatingAdd {
                if (state.isAdmin) {
                    navController.navigate(route = "busstopCreate")
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->

        Column (
            modifier = Modifier
                .padding(innerPadding)
                .padding(MaterialTheme.dimensions.paddingSmall)
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        activity?.currentFocus?.let { view ->
                            val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                            imm.hideSoftInputFromWindow(view.windowToken, 0)
                            focusManager.clearFocus()
                        }
                    })
                }
        ) {
            BusStopsFilter(
                modifier = Modifier.fillMaxWidth(),
                value = state.filter,
                onValueChange = model::setFilter,
            )

            AnimatedContent(
                targetState = state.busstops.isEmpty() || state.filtered.isEmpty(),
                transitionSpec = { fadeIn().togetherWith(fadeOut()) }
            ) { empty ->
                empty.then {
                    Text(
                        stringResource(
                            if (state.filtered.isEmpty()) R.string.no_busstops_found
                            else R.string.no_busstops
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .wrapContentSize(Alignment.Center),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }.otherwise {
                    BusStopsList(
                        busstops = state.filtered,
                        onTap = { busstop ->
                            activity?.currentFocus?.let { view ->
                                val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                                imm.hideSoftInputFromWindow(view.windowToken, 0)
                            }

                            model.useBusStop(busstop)

                            navController.navigate("busstopView/${busstop.id}")
                        },
                        onDelete = { busstop ->
                            busstopToDelete = busstop
                        },
                        canDelete = state.isAdmin,
                        listSate = listState,
                        modifier = Modifier.fillMaxSize()
                            .padding(top = MaterialTheme.dimensions.paddingSmall)
                    )
                }
            }
        }
    }

    if (state.isAdmin) {
        busstopToDelete?.let { busstop ->
            ConfirmationDialog(
                title = stringResource(R.string.confirm_delete),
                text = stringResource(R.string.delete_question, busstop.name),
                onCancel = { busstopToDelete = null },
                onConfirm = {
                    model.deleteBusStop(busstop)
                    busstopToDelete = null
                },
                confirmText = stringResource(R.string.delete)
            )
        }
    }

    state.message?.let { msg ->
        ConfirmationDialog(
            title = "Message",
            text = msg,
            onCancel = model::dismissMessage,
            onConfirm = model::dismissMessage,
            confirmText = "OK"
        )
    }


    LaunchedEffect(state.filter) {
        listState.scrollToItem(0)
    }
}
