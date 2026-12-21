package fe.android.compose.dialog.helper.confirm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
public fun <T : Any> ConfirmActionDialog(
    state: ConfirmActionDialogState<T>,
    onConfirm: (T) -> Unit,
    onDismiss: ((T) -> Unit)? = null,
    content: @Composable (T) -> Unit,
) {
    val event by state.dialogEventFlow.collectAsStateWithLifecycle()
    LaunchedEffect(key1 = event) {
        state.consumeEvent(onConfirm = onConfirm, onDismiss = onDismiss)
    }
    if (event is ConfirmActionDialogEvent.Open<*>) {
        content((event as ConfirmActionDialogEvent.Open<*>).input as T)
    }
}

@Composable
public fun <T : Any> rememberConfirmActionDialog(): ConfirmActionDialogState<T> {
    return rememberSaveable(saver = ConfirmActionDialogState.Saver()) { ConfirmActionDialogState() }
}
