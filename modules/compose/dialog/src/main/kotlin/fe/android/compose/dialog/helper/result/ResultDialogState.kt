package fe.android.compose.dialog.helper.result

import android.os.Parcelable
import fe.android.compose.dialog.helper.ComposeSaver
import fe.android.compose.dialog.helper.createSaver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

public class ResultDialogState<R : Any>(
    private val initialState: DialogEvent<R> = DialogEvent.Idle as DialogEvent<R>
) {
    private val _dialogEventFlow = MutableStateFlow<DialogEvent<*>>(initialState)
    public val dialogEventFlow: StateFlow<DialogEvent<*>> = _dialogEventFlow.asStateFlow()

    public val isOpen: Boolean
        get() = _dialogEventFlow.value == DialogEvent.Open

    public suspend fun consumeEvent(
        onClose: (R) -> Unit,
        onDismiss: (() -> Unit)? = null,
    ) {
        val nextEvent = when (val event = _dialogEventFlow.value) {
            is DialogEvent.Closed<*> -> {
                onClose(event.result as R)
                DialogEvent.Idle
            }

            DialogEvent.Dismissed -> {
                onDismiss?.invoke()
                DialogEvent.Idle
            }

            else -> null
        }
        if (nextEvent == null) return
        _dialogEventFlow.emit(nextEvent)
    }

    public fun dismiss() {
        _dialogEventFlow.tryEmit(DialogEvent.Dismissed)
    }

    public fun close(result: R) {
        _dialogEventFlow.tryEmit(DialogEvent.Closed(result))
    }

    public fun open() {
        _dialogEventFlow.tryEmit(DialogEvent.Open)
    }

    public companion object {
        @Suppress("FunctionName")
        public fun <R : Any> Saver(): ComposeSaver<ResultDialogState<R>, DialogEvent<R>> {
            return createSaver(
                save = { it.initialState },
                restore = { ResultDialogState(it) }
            )
        }
    }
}

@Parcelize
public sealed interface DialogEvent<R : Any> : Parcelable {
    public data object Idle : DialogEvent<Nothing>
    public data object Open : DialogEvent<Nothing>
    public data object Dismissed : DialogEvent<Nothing>
    public data class Closed<R : Any>(val result: @RawValue R) : DialogEvent<R>
}
