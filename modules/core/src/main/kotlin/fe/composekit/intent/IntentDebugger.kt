package fe.composekit.intent

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import fe.composekit.core.AndroidVersion
import java.lang.reflect.Array.get
import java.lang.reflect.Array.getLength

private const val NESTED_VALUE_DEPTH_MAX = 8

public fun Intent.toDebugString(): String {
    val fields = arrayOf(
        "action=${safeFormat(action)}",
        "data=${safeFormat(data)}",
        "type=${safeFormat(type)}",
        "identifier=${safeFormat(if (AndroidVersion.isAtLeastApi29Q()) this.identifier else null)}",
        "component=${safeFormat(component)}",
        "package=${safeFormat(`package`)}",
        "categories=${safeFormat(categories?.sorted())}",
        "flags=0x${Integer.toHexString(flags)}",
        "sourceBounds=${safeFormat(sourceBounds)}",
        "clipData=${safeFormat(clipData)}",
        "selector=${safeFormat(selector)}",
        "extras=${safeFormat(this@toDebugString.extras)}"
    )

    return fields.joinToString(prefix = "Intent(", postfix = ")")
}

private fun safeFormat(value: Any?, depth: Int = 0): String {
    fun format(value: Any?, depth: Int = 0): String {
        if (value == null) {
            return "null"
        }
        if (depth >= NESTED_VALUE_DEPTH_MAX) {
            return "<maximum depth reached>"
        }
        if (value.javaClass.isArray) {
            val length = getLength(value)
            return (0 until length).toArrayString { index ->
                safeFormat(get(value, index), depth + 1)
            }
        }

        return when (value) {
            is String -> """"$value""""
            is CharSequence -> """"$value""""
            is ComponentName -> value.flattenToString()
            is Uri -> value.toString()
            is Bundle -> value.keySet().sorted().toObjectString { key ->
                """"$key"=${safeFormat(value.get(key), depth + 1)}"""
            }

            is Intent -> value.toDebugString()
            is Map<*, *> -> value.entries.toObjectString { [key, entryValue] ->
                "${safeFormat(key, depth + 1)}=${safeFormat(entryValue, depth + 1)}"
            }

            is Iterable<*> -> value.toArrayString {
                safeFormat(it, depth + 1)
            }

            else -> "${value.javaClass.simpleName}($value)"
        }
    }

    return try {
        format(value, depth)
    } catch (exception: Exception) {
        "<${exception.javaClass.simpleName}: ${exception.message}>"
    }
}

private fun <T> Iterable<T>.toArrayString(transform: (T) -> CharSequence): String {
    return joinToString(prefix = "[", postfix = "]", transform = transform)
}

private fun <T> Iterable<T>.toObjectString(transform: (T) -> CharSequence): String {
    return joinToString(prefix = "{", postfix = "}", transform = transform)
}
