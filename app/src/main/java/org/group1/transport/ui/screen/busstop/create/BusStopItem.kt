package org.group1.transport.ui.screen.busstop.create

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import org.group1.transport.R
import org.group1.transport.lang.then

@Composable
fun BusStopItem(
    value: TextFieldValue,
    isError: Boolean,
    onValueChange: (TextFieldValue) -> Unit,
    onDone: () -> Boolean,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val activity = LocalActivity.current

    OutlinedTextField(
        modifier = modifier,
        label = {
            Text(stringResource(R.string.busstop_item))
        },
        value = value,
        isError = isError,
        onValueChange = {
            onValueChange(it)
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                onDone().then {
                    activity?.currentFocus?.let { view ->
                        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                        imm.hideSoftInputFromWindow(view.windowToken, 0)
                        focusManager.clearFocus()
                    }
                }
            }
        )
    )
}
