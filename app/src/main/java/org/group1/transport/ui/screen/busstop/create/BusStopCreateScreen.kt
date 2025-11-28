package org.group1.transport.ui.screen.busstop.create

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import org.group1.transport.R
import org.group1.transport.ui.compose.FloatingSave
import org.group1.transport.ui.compose.LabeledTextField
import org.group1.transport.ui.compose.TopBar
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
    val focusRequester = remember { FocusRequester() }
    var itemValue by remember { mutableStateOf(TextFieldValue("")) }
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
                onDone = {
                    var isValid = false
                    model.viewModelScope.launch {
                        isValid = model.validateName()
                    }
                    isValid
                }
            )

            BusStopItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .padding(top = MaterialTheme.dimensions.paddingSmall),
                value = itemValue,
                isError = state.itemError,
                onValueChange = {
                    itemValue = it
                    model.setItem(it.text)
                },
                onDone = model::addItem
            )

            BusStopItemsList(
                items = state.busstop.items,
                included = state.busstop.included,
                onDelete = model::deleteItem,
                onClick = model::editItem,
                modifier = Modifier.fillMaxWidth()
                    .padding(top = MaterialTheme.dimensions.paddingSmall)
            )
        }
    }

    LaunchedEffect(Unit) {
        model.actions.flowWithLifecycle(lifecycleOwner.lifecycle).collect { action ->
            when (action) {
                BusStopCreateAction.Back -> navController.popBackStack()
                is BusStopCreateAction.EditItem -> {
                    focusRequester.requestFocus()
                    itemValue = TextFieldValue(
                        text = state.item,
                        selection = TextRange(state.item.length)
                    )
                }
            }
        }
    }
}
