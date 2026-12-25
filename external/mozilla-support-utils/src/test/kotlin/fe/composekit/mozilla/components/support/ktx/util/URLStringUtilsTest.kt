package fe.composekit.mozilla.components.support.ktx.util

import android.os.Build
import android.text.SpannableString
import android.text.Spanned
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
class URLStringUtilsTest {
    @Test
    fun classifiesSpacesOutsideHttpAuthority() {
        assertTrue(URLStringUtils.isURLLike("https://example.com/a b"))
        assertTrue(URLStringUtils.isURLLike("localhost:8000/a b"))
        assertTrue(URLStringUtils.isURLLike("example.com/r?u=https://other.example/a b"))
        assertFalse(URLStringUtils.isURLLike("https://exa mple.com/a"))
        assertFalse(URLStringUtils.isURLLike("example.com/a b"))
        assertTrue(URLStringUtils.isSearchTerm("javascript:alert('a b')"))
    }

    @Test
    fun normalizesSpacesOnlyAfterHttpAuthority() {
        assertEquals(
            "http://example.com/a%20b?q=c%20d#e%20f",
            URLStringUtils.toNormalizedURL("example.com/a b?q=c d#e f"),
        )
        assertEquals("custom:a b", URLStringUtils.toNormalizedURL("custom:a b"))
        assertEquals("https://exa mple.com/a%20b", URLStringUtils.encodeSpacesAfterAuthority("https://exa mple.com/a b"))
    }

    @Test
    fun losslessFormattingPreservesReservedAndInvalidEscapes() {
        assertEquals(
            "https://example.com/тест%20file",
            URLStringUtils.toLosslessDisplayUrl("https://example.com/%D1%82%D0%B5%D1%81%D1%82%20file"),
        )
        assertEquals(
            "https://example.com/тест file",
            URLStringUtils.toLosslessEditableUrl("https://example.com/%D1%82%D0%B5%D1%81%D1%82%20file"),
        )
        assertEquals("https://example.com/%252F/%41", URLStringUtils.toLosslessEditableUrl("https://example.com/%252F/%41"))
        assertEquals("https://example.com/%FF", URLStringUtils.toLosslessEditableUrl("https://example.com/%FF"))
        assertEquals("data:text/plain,%41", URLStringUtils.toLosslessEditableUrl("data:text/plain,%41"))
    }

    @Test
    fun displayFormattingKeepsAuthoritySpans() {
        val url = SpannableString("https://example.com/%D1%82%D0%B5%D1%81%D1%82")
        val span = Any()
        url.setSpan(span, 8, 19, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)

        val displayed = URLStringUtils.toDisplayUrl(url)

        assertEquals("example.com/тест", displayed.toString())
        val spanned = assertIs<Spanned>(displayed)
        assertEquals(0, spanned.getSpanStart(span))
        assertEquals("example.com".length, spanned.getSpanEnd(span))
    }
}
