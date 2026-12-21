package fe.android.compose.dialog.helper.input

import android.os.Parcelable
import fe.android.compose.dialog.helper.ComposeSaver
import fe.android.compose.dialog.helper.createSaver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

public class InputResultDialogState<Input : Any, Result : Any>(
    private val initialState: InputDialogEvent<Input, Result> = InputDialogEvent.Idle as InputDialogEvent<Input, Result>
) {
    private val _dialogEventFlow = MutableStateFlow<InputDialogEvent<*, *>>(initialState)
    public val dialogEventFlow: StateFlow<InputDialogEvent<*, *>> = _dialogEventFlow.asStateFlow()

    public val isOpen: Boolean
        get() = _dialogEventFlow.value is InputDialogEvent.Open<*>

    public suspend fun consumeEvent(
        onClose: (Result) -> Unit,
        onDismiss: (() -> Unit)? = null,
    ) {
        val nextEvent = when (val event = _dialogEventFlow.value) {
            is InputDialogEvent.Closed<*> -> {
                onClose(event.result as Result)
                InputDialogEvent.Idle
            }

            InputDialogEvent.Dismissed -> {
                onDismiss?.invoke()
                InputDialogEvent.Idle
            }

            else -> null
        }
        if (nextEvent == null) return
        _dialogEventFlow.emit(nextEvent)
    }

    public fun dismiss() {
        _dialogEventFlow.tryEmit(InputDialogEvent.Dismissed)
    }

    public fun close(result: Result) {
        _dialogEventFlow.tryEmit(InputDialogEvent.Closed(result))
    }

    public fun open(input: Input) {
        _dialogEventFlow.tryEmit(InputDialogEvent.Open(input))
    }

    public companion object {
        @Suppress("FunctionName")
        public fun <I : Any, R : Any> Saver(): ComposeSaver<InputResultDialogState<I, R>, InputDialogEvent<I, R>> {
            return createSaver(
                save = { it.initialState },
                restore = { InputResultDialogState(it) }
            )
        }
    }
}

@Parcelize
public sealed interface InputDialogEvent<I : Any, R : Any> : Parcelable {
    public data object Idle : InputDialogEvent<Nothing, Nothing>
    public data class Open<I : Any>(val input: @RawValue I) : InputDialogEvent<I, Nothing>
    public data object Dismissed : InputDialogEvent<Nothing, Nothing>
    public data class Closed<R : Any>(val result: @RawValue R) : InputDialogEvent<Nothing, R>
}
