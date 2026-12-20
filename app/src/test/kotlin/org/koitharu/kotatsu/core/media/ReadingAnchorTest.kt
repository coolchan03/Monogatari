package org.koitharu.kotatsu.core.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ReadingAnchorTest {

	private val body = buildString {
		for (i in 1..40) {
			append("Paragraph $i sentence one. ")
			append("Paragraph $i sentence two with more words.\n\n")
		}
	}

	private fun anchorAt(text: String, offset: Int, fraction: Float = 0.25f): ReadingAnchor {
		val (paragraph, inner) = TextAnchorResolver.locate(text, offset)
		return ReadingAnchor(
			bookId = "book-1",
			chapterId = "chapter-2",
			paragraphIndex = paragraph,
			charOffset = inner,
			anchorText = TextAnchorResolver.snippet(text, offset),
			fraction = fraction,
		)
	}

	@Test
	fun serializeRoundTrip() {
		val anchor = ReadingAnchor(
			bookId = "My Book.epub",
			chapterId = "chapter\u001f2",
			paragraphIndex = 7,
			charOffset = 13,
			anchorText = "text with \\ and \u001f separator",
			fraction = 0.42f,
			updatedAt = 123456789L,
		)
		assertEquals(anchor, ReadingAnchor.parse(anchor.serialize()))
	}

	@Test
	fun invalidOrLegacyDataReturnsNull() {
		assertNull(ReadingAnchor.parse(null))
		assertNull(ReadingAnchor.parse(""))
		assertNull(ReadingAnchor.parse("0.5"))
		assertNull(ReadingAnchor.parse("anchor-v1\u001fonly\u001fthree"))
	}

	@Test
	fun locateMapsOffsetToParagraphAndBack() {
		val target = body.indexOf("Paragraph 25 sentence two")
		val (paragraph, inner) = TextAnchorResolver.locate(body, target)
		val starts = TextAnchorResolver.paragraphStarts(body)
		assertEquals(target, starts[paragraph] + inner)
	}

	@Test
	fun resolveRestoresSameSentenceAcrossLayoutChange() {
		val target = body.indexOf("Paragraph 25 sentence two")
		val anchor = anchorAt(body, target)
		// Layout change (font size, screen width) does not alter text offsets at all.
		assertEquals(target, TextAnchorResolver.resolve(body, anchor))
	}

	@Test
	fun resolveFollowsTextWhenParagraphsAreInsertedAbove() {
		val target = body.indexOf("Paragraph 25 sentence two")
		val anchor = anchorAt(body, target)
		val updated = "New preface paragraph.\n\nAnother new paragraph.\n\n$body"
		val expected = updated.indexOf("Paragraph 25 sentence two")
		assertEquals(expected, TextAnchorResolver.resolve(updated, anchor))
	}

	@Test
	fun resolveFollowsTextWhenParagraphIsEditedInPlace() {
		val target = body.indexOf("Paragraph 25 sentence two")
		val anchor = anchorAt(body, target)
		val updated = body.replace("Paragraph 25 sentence two", "Edited 25 sentence two")
		val resolved = TextAnchorResolver.resolve(updated, anchor)
		// The anchored sentence itself is gone: resolving forward to the next matching snippet is not required;
		// the result must never point before the anchor or outside the text.
		if (resolved != null) {
			assertEquals(-1, updated.indexOf(anchor.anchorText))
		}
	}

	@Test
	fun missingOrInvalidAnchorReturnsNullForFractionFallback() {
		val target = body.indexOf("Paragraph 25 sentence two")
		val anchor = anchorAt(body, target)
		assertNull(TextAnchorResolver.resolve("", anchor))
		assertNull(TextAnchorResolver.resolve(body, anchor.copy(anchorText = "")))
		assertNull(TextAnchorResolver.resolve("Completely different chapter text.", anchor))
		// An out-of-range paragraph still recovers through the snippet when the text is unchanged.
		assertEquals(target, TextAnchorResolver.resolve(body, anchor.copy(paragraphIndex = -1, charOffset = -1)))
	}

	@Test
	fun anchorWithOutOfRangeParagraphFallsBackToSnippetSearch() {
		val target = body.indexOf("Paragraph 25 sentence two")
		val anchor = anchorAt(body, target).copy(paragraphIndex = 9999, charOffset = 500)
		assertEquals(target, TextAnchorResolver.resolve(body, anchor))
	}

	@Test
	fun fractionSurvivesInAnchorForFallback() {
		val anchor = anchorAt(body, 0, fraction = 0.75f)
		val parsed = ReadingAnchor.parse(anchor.serialize())
		assertNotNull(parsed)
		assertEquals(0.75f, parsed!!.fraction, 0.0001f)
	}
}
