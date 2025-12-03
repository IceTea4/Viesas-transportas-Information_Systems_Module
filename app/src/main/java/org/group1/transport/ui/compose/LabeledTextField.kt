package org.group1.transport.ui.compose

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
import androidx.compose.ui.text.input.ImeAction
import org.group1.transport.lang.then

@Composable
fun LabeledTextField(
    label: String,
    value: String,
    isSingleLine: Boolean,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    onDone: () -> Boolean,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val focusManager = LocalFocusManager.current
    val activity = LocalActivity.current

    OutlinedTextField(
        modifier = modifier,
        label = {
            Text(label)
        },
        value = value,
        isError = isError,
        onValueChange = onValueChange,
        singleLine = isSingleLine,
        keyboardOptions = keyboardOptions.copy(
            imeAction = if (isSingleLine) ImeAction.Done else keyboardOptions.imeAction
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
