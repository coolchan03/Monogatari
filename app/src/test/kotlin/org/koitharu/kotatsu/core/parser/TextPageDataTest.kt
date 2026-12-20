package org.koitharu.kotatsu.core.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TextPageDataTest {

	@Test
	fun decodesBase64HtmlAsUtf8() {
		val html = "<p>Hello — chapter «1»</p>"
		val base64 = java.util.Base64.getEncoder().encodeToString(html.toByteArray(Charsets.UTF_8))
		val url = "data:text/html;charset=utf-8;base64,$base64"
		assertTrue(TextPageData.isDataUrl(url))
		assertEquals(html, TextPageData.decode(url))
	}

	@Test
	fun decodesWithoutCharsetParameter() {
		val html = "<p>x</p>"
		val base64 = java.util.Base64.getEncoder().encodeToString(html.toByteArray(Charsets.UTF_8))
		assertEquals(html, TextPageData.decode("data:text/html;base64,$base64"))
	}

	@Test
	fun decodesPercentEncodedHtml() {
		assertEquals("<p>a b</p>", TextPageData.decode("data:text/html,%3Cp%3Ea%20b%3C/p%3E"))
	}

	@Test
	fun rejectsNonDataUrls() {
		assertFalse(TextPageData.isDataUrl("https://example.org/chapter/1"))
		assertNull(TextPageData.decode("https://example.org/chapter/1"))
	}

	@Test
	fun rejectsMalformedDataUrls() {
		assertNull(TextPageData.decode("data:text/html;base64"))
		assertNull(TextPageData.decode("data:text/html,%ZZ"))
		assertNull(TextPageData.decode("data:text/html;base64,!!!not-base64!!!"))
	}
}
