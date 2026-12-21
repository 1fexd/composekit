package fe.android.compose.dialog.helper.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
public fun <I : Any, R : Any> InputResultDialog(
    state: InputResultDialogState<I, R>,
    onClose: (R) -> Unit,
    onDismiss: (() -> Unit)? = null,
    content: @Composable (I) -> Unit,
) {
    val event by state.dialogEventFlow.collectAsStateWithLifecycle()
    LaunchedEffect(key1 = event) {
        state.consumeEvent(onClose = onClose, onDismiss = onDismiss)
    }
    if (event is InputDialogEvent.Open<*>) {
        content((event as InputDialogEvent.Open<*>).input as I)
    }
}

@Deprecated("Use renamed method", replaceWith = ReplaceWith("rememberInputResultDialogState<I, R>()"))
@Composable
public fun <I : Any, R : Any> rememberInputResultDialog(): InputResultDialogState<I, R> {
    return rememberInputResultDialogState()
}

@Composable
public fun <I : Any, R : Any> rememberInputResultDialogState(): InputResultDialogState<I, R> {
    return rememberSaveable(saver = InputResultDialogState.Saver()) { InputResultDialogState() }
}
