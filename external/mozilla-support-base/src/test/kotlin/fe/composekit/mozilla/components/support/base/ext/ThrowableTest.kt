package fe.composekit.mozilla.components.support.base.ext

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
class ThrowableTest {
    @Test
    fun usesClassNameWhenThrowableOverridesToString() {
        val throwable = CustomThrowable()
        val stacktrace = getStacktrace(throwable)

        assertEquals("CustomThrowable", stacktrace.getString("type"))
        assertEquals("fe.composekit.mozilla.components.support.base.ext.ThrowableTest", stacktrace.getString("module"))
        assertEquals("message", stacktrace.getString("value"))
    }

    @Test
    fun fallsBackToThrowableStringForAnonymousClass() {
        val throwable = object : RuntimeException("message") {
            override fun toString(): String = "example.CustomException: message"
        }
        val stacktrace = getStacktrace(throwable)

        assertEquals("CustomException", stacktrace.getString("type"))
        assertEquals("example", stacktrace.getString("module"))
    }

    private fun getStacktrace(throwable: Throwable): JSONObject {
        return JSONObject(throwable.getStacktraceAsJsonString())
            .getJSONObject("exception")
            .getJSONArray("values")
            .getJSONObject(0)
            .getJSONObject("stacktrace")
    }

    private class CustomThrowable : RuntimeException("message") {
        override fun toString(): String = "not.the.RealException: message"
    }
}
