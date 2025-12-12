package org.group1.transport.ui.screen.busstop.create

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.navigation.NavHostController
import org.group1.transport.R
import org.group1.transport.ui.compose.FloatingSave
import org.group1.transport.ui.compose.LabeledTextField
import org.group1.transport.ui.compose.TopBar
import org.group1.transport.ui.screen.busstops.BusStopsList
import org.group1.transport.ui.theme.dimensions
import org.koin.androidx.compose.navigation.koinNavViewModel

@Composable
fun BusStopCreateScreen(
    navController: NavHostController,
    model: BusStopCreateModel = koinNavViewModel()
) {
    val state by model.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = LocalActivity.current

    Scaffold(modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(navController)
        },
        floatingActionButton = {
            FloatingSave {
                focusManager.clearFocus()
                model.save()
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->

        Column(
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
            LabeledTextField(
                label = stringResource(R.string.busstop_name),
                modifier = Modifier.fillMaxWidth(),
                value = state.busstop.name,
                isSingleLine = true,
                isError = state.nameError,
                onValueChange = model::setName,
                onDone = { true }
            )

            LabeledTextField(
                label = stringResource(R.string.busstop_address),
                modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.dimensions.paddingSmall),
                value = state.busstop.address,
                isSingleLine = true,
                isError = state.addressError,
                onValueChange = model::setAddress,
                onDone = { true }
            )

            LabeledTextField(
                label = stringResource(R.string.busstop_latitude),
                modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.dimensions.paddingSmall),
                value = if (state.busstop.latitude == 0.0) "" else state.busstop.latitude.toString(),
                isSingleLine = true,
                isError = state.latitudeError,
                onValueChange = model::setLatitude,
                onDone = { true },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            LabeledTextField(
                label = stringResource(R.string.busstop_longitude),
                modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.dimensions.paddingSmall),
                value = if (state.busstop.longitude == 0.0) "" else state.busstop.longitude.toString(),
                isSingleLine = true,
                isError = state.longitudeError,
                onValueChange = model::setLongitude,
                onDone = { true },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

//            BusStopsList(
//                busstops = state,
//                onTap = { busstop ->
//                    activity?.currentFocus?.let { view ->
//                        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
//                        imm.hideSoftInputFromWindow(view.windowToken, 0)
//                    }
//
//                    model.useBusStop(busstop)
//
//                    navController.navigate("busstopView/${busstop.id}")
//                },
//                onDelete = { busstop ->
//                    busstopToDelete = busstop
//                },
//                listSate = listState,
//                modifier = Modifier.fillMaxSize()
//                    .padding(top = MaterialTheme.dimensions.paddingSmall)
//            )
        }
    }

    LaunchedEffect(Unit) {
        model.actions.flowWithLifecycle(lifecycleOwner.lifecycle).collect { action ->
            when (action) {
                BusStopCreateAction.Back -> navController.popBackStack()
            }
        }
    }
}
