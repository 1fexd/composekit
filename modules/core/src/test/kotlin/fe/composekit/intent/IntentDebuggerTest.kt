package fe.composekit.intent

import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Bundle
import assertk.assertThat
import assertk.assertions.isEqualTo
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.testSuite
import de.infix.testBalloon.integration.robolectric.RobolectricTestSuiteContent
import de.infix.testBalloon.integration.robolectric.robolectric
import de.infix.testBalloon.integration.robolectric.robolectricTestSuite

val IntentDebugger_TestSuite by testSuite {
    robolectricTestSuite<IntentDebuggerTest>(
        "API level ${Build.VERSION_CODES.Q}",
        testConfig = TestConfig.robolectric {
            sdk = Build.VERSION_CODES.Q
        }
    )
}

internal class IntentDebuggerTest : RobolectricTestSuiteContent({
    testSuite("toDebugString") {
        test("includes all intent fields and formats extras recursively") {
            val intent = buildIntent(
                action = Intent.ACTION_VIEW,
                uri = android.net.Uri.parse("https://example.com"),
                componentName = ComponentName("fe.linksheet", "TargetActivity"),
            ) {
                identifier = "editor"
                `package` = "fe.linksheet"
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra("text", "hello")
                putExtra("numbers", intArrayOf(1, 2))
                putExtra("nested", Bundle().apply { putBoolean("enabled", true) })
                setDataAndType(android.net.Uri.parse("https://example.com"), "text/plain")
            }

            val result = intent.toDebugString()

            val expected = "Intent(" +
                "action=\"android.intent.action.VIEW\", " +
                "data=https://example.com, " +
                "type=\"text/plain\", " +
                "identifier=\"editor\", " +
                "component=fe.linksheet/TargetActivity, " +
                "package=\"fe.linksheet\", " +
                "categories=[\"android.intent.category.BROWSABLE\"], " +
                "flags=0x10000000, " +
                "sourceBounds=null, " +
                "clipData=null, " +
                "selector=null, " +
                "extras={\"nested\"={\"enabled\"=Boolean(true)}, " +
                "\"numbers\"=[Integer(1), Integer(2)], \"text\"=\"hello\"})"
            assertThat(result).isEqualTo(expected)
        }

        test("handles an empty intent") {
            val result = Intent().toDebugString()

            assertThat(result).isEqualTo(
                "Intent(action=null, data=null, type=null, identifier=null, component=null, " +
                    "package=null, categories=null, flags=0x0, sourceBounds=null, clipData=null, " +
                    "selector=null, extras=null)"
            )
        }
    }
})
