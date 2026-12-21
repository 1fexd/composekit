package fe.android.compose.dialog.helper.result

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
public fun <R : Any> ResultDialog(
    state: ResultDialogState<R>,
    onClose: (R) -> Unit,
    onDismiss: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val event by state.dialogEventFlow.collectAsStateWithLifecycle()
    LaunchedEffect(key1 = event) {
        state.consumeEvent(onClose = onClose, onDismiss = onDismiss)
    }
    if (event is DialogEvent.Open) {
        content()
    }
}

@Composable
public fun <R : Any> rememberResultDialogState(): ResultDialogState<R> {
    return rememberSaveable(saver = ResultDialogState.Saver()) { ResultDialogState() }
}
