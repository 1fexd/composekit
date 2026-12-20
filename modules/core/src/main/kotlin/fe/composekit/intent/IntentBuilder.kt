package fe.composekit.intent

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlin.reflect.KClass

public inline fun buildIntent(
    action: String? = null,
    uri: Uri? = null,
    componentName: ComponentName? = null,
    block: Intent.() -> Unit = {},
): Intent {
    val intent = Intent(action, uri)
    if (componentName != null) {
        intent.component = componentName
    }

    block(intent)
    return intent
}

public inline fun buildIntent(context: Context, cls: KClass<*>, block: Intent.() -> Unit = {}): Intent {
    return buildIntent(componentName = ComponentName(context, cls.java), block = block)
}

public inline fun buildIntent(block: Intent.() -> Unit): Intent {
    return Intent().apply(block)
}
