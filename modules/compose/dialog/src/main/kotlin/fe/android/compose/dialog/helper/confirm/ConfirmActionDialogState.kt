package fe.android.compose.dialog.helper.confirm

import android.os.Parcelable
import fe.android.compose.dialog.helper.ComposeSaver
import fe.android.compose.dialog.helper.createSaver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

public class ConfirmActionDialogState<R : Any>(
    private val initialState: ConfirmActionDialogEvent<R> = ConfirmActionDialogEvent.Idle as ConfirmActionDialogEvent<R>
) {
    private val _dialogEventFlow = MutableStateFlow<ConfirmActionDialogEvent<*>>(initialState)
    public val dialogEventFlow: StateFlow<ConfirmActionDialogEvent<*>> = _dialogEventFlow.asStateFlow()

    public val isOpen: Boolean
        get() = _dialogEventFlow.value is ConfirmActionDialogEvent.Open<*>

    public suspend fun consumeEvent(
        onConfirm: (R) -> Unit,
        onDismiss: ((R) -> Unit)? = null,
    ) {
        val nextEvent = when (val event = _dialogEventFlow.value) {
            is ConfirmActionDialogEvent.Confirmed<*> -> {
                onConfirm(event.result as R)
                ConfirmActionDialogEvent.Idle
            }

            is ConfirmActionDialogEvent.Dismissed<*> -> {
                onDismiss?.invoke(event.result as R)
                ConfirmActionDialogEvent.Idle
            }

            else -> null
        }
        if (nextEvent == null) return
        _dialogEventFlow.emit(nextEvent)
    }

    public fun dismiss() {
        _dialogEventFlow.tryEmit(ConfirmActionDialogEvent.Dismissed(false))
    }

    public fun confirm() {
        _dialogEventFlow.tryEmit(ConfirmActionDialogEvent.Confirmed(true))
    }

    public fun open(input: R) {
        _dialogEventFlow.tryEmit(ConfirmActionDialogEvent.Open(input))
    }

    public companion object {
        @Suppress("FunctionName")
        public fun <R : Any> Saver(): ComposeSaver<ConfirmActionDialogState<R>, ConfirmActionDialogEvent<R>> {
            return createSaver(
                save = { it.initialState },
                restore = { ConfirmActionDialogState(it) }
            )
        }
    }
}

@Parcelize
public sealed interface ConfirmActionDialogEvent<R : Any> : Parcelable {
    public data object Idle : ConfirmActionDialogEvent<Nothing>
    public data class Open<R : Any>(val input: @RawValue R) : ConfirmActionDialogEvent<Nothing>
    public data class Dismissed<R : Any>(val result: @RawValue R) : ConfirmActionDialogEvent<Nothing>
    public data class Confirmed<R : Any>(val result: @RawValue R) : ConfirmActionDialogEvent<R>
}
