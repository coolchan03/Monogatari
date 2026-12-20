package org.koitharu.kotatsu.core.media

/**
 * Text-anchored reading position shared by the EPUB, TXT/HTML and online book readers.
 *
 * Pixels and scroll fractions depend on font size, margins and screen width. The anchor records the paragraph
 * and character offset of the first visible text plus a short snippet of the surrounding text, so the reader
 * can return to the same sentence after reflow. The scroll fraction is kept as a fallback for when the text
 * changed so much that the anchor cannot be found.
 *
 * Pure data + string helpers only: no Android types, so it is unit-tested on the JVM.
 */
data class ReadingAnchor(
	val bookId: String,
	val chapterId: String,
	val paragraphIndex: Int,
	val charOffset: Int,
	val anchorText: String,
	val fraction: Float,
	val updatedAt: Long = System.currentTimeMillis(),
) {

	fun serialize(): String = buildString {
		append(VERSION)
		append(FIELD_SEP).append(escape(bookId))
		append(FIELD_SEP).append(escape(chapterId))
		append(FIELD_SEP).append(paragraphIndex)
		append(FIELD_SEP).append(charOffset)
		append(FIELD_SEP).append(escape(anchorText))
		append(FIELD_SEP).append(fraction)
		append(FIELD_SEP).append(updatedAt)
	}

	companion object {

		internal const val VERSION = "anchor-v1"
		private const val FIELD_SEP = '\u001f'
		private const val ESCAPE = '\\'

		/** Older saved data without an anchor returns null and the caller falls back to the scroll fraction. */
		fun parse(raw: String?): ReadingAnchor? {
			if (raw.isNullOrBlank()) return null
			val fields = splitEscaped(raw)
			if (fields.size != 8 || fields[0] != VERSION) return null
			return ReadingAnchor(
				bookId = unescape(fields[1]),
				chapterId = unescape(fields[2]),
				paragraphIndex = fields[3].toIntOrNull() ?: return null,
				charOffset = fields[4].toIntOrNull() ?: return null,
				anchorText = unescape(fields[5]),
				fraction = fields[6].toFloatOrNull() ?: return null,
				updatedAt = fields[7].toLongOrNull() ?: 0L,
			)
		}

		private fun escape(value: String): String = buildString(value.length) {
			for (c in value) {
				if (c == FIELD_SEP || c == ESCAPE) append(ESCAPE)
				append(c)
			}
		}

		private fun unescape(value: String): String = buildString(value.length) {
			var escaped = false
			for (c in value) {
				if (escaped) {
					append(c)
					escaped = false
				} else if (c == ESCAPE) {
					escaped = true
				} else {
					append(c)
				}
			}
		}

		private fun splitEscaped(raw: String): List<String> {
			val result = ArrayList<String>(8)
			val current = StringBuilder()
			var escaped = false
			for (c in raw) {
				when {
					escaped -> {
						current.append(c)
						escaped = false
					}

					c == ESCAPE -> {
						current.append(c)
						escaped = true
					}

					c == FIELD_SEP -> {
						result.add(current.toString())
						current.setLength(0)
					}

					else -> current.append(c)
				}
			}
			result.add(current.toString())
			return result
		}
	}
}

/**
 * Converts between character offsets of a plain text body and paragraph-and-character anchors.
 *
 * A paragraph starts at the body start and after every run of line breaks. [resolve] tolerates paragraphs
 * inserted or removed above the saved location by searching for the saved text snippet.
 */
object TextAnchorResolver {

	private const val SNIPPET_LENGTH = 48

	/** Start offsets of all paragraphs in [text], ascending. */
	fun paragraphStarts(text: String): IntArray {
		val starts = ArrayList<Int>()
		starts.add(0)
		var i = 0
		while (i < text.length) {
			val c = text[i]
			if (c == '\n' || c == '\r') {
				var j = i + 1
				while (j < text.length && (text[j] == '\n' || text[j] == '\r')) j++
				// Leading spaces or tabs of the next paragraph are part of its text, not a new paragraph.
				if (j < text.length) starts.add(j)
				i = j
			} else {
				i++
			}
		}
		return starts.toIntArray()
	}

	/** Paragraph index and offset inside it for a character [offset] of [text]. */
	fun locate(text: String, offset: Int): Pair<Int, Int> {
		if (offset <= 0) return 0 to 0
		val starts = paragraphStarts(text)
		var low = 0
		var high = starts.size - 1
		var index = 0
		while (low <= high) {
			val mid = (low + high) ushr 1
			if (starts[mid] <= offset) {
				index = mid
				low = mid + 1
			} else {
				high = mid - 1
			}
		}
		return index to (offset - starts[index])
	}

	/** Snippet of the text at [offset], with whitespace collapsed, used to recover the position. */
	fun snippet(text: String, offset: Int): String {
		if (text.isEmpty()) return ""
		val start = offset.coerceIn(0, text.length)
		val end = (start + SNIPPET_LENGTH).coerceAtMost(text.length)
		return text.substring(start, end).replace(WHITESPACE, " ").trim()
	}

	/**
	 * Character offset for [anchor] in [text], or null when the anchor cannot be found.
	 *
	 * 1. Try the saved paragraph start plus the character offset, if the anchor text is still there.
	 * 2. Otherwise search the text for the anchor snippet (paragraph insertions or small edits).
	 * 3. Otherwise null: the caller falls back to the saved scroll fraction.
	 */
	fun resolve(text: String, anchor: ReadingAnchor): Int? {
		if (text.isEmpty()) return null
		val needle = anchor.anchorText.replace(WHITESPACE, " ").trim()
		if (needle.isEmpty()) return null
		val starts = paragraphStarts(text)
		if (anchor.paragraphIndex in starts.indices && anchor.charOffset >= 0) {
			val candidate = (starts[anchor.paragraphIndex] + anchor.charOffset).coerceIn(0, text.length)
			if (matchesAt(text, candidate, needle)) return candidate
		}
		val found = normalizedIndexOf(text, needle)
		return if (found >= 0) found else null
	}

	private val WHITESPACE = Regex("\\s+")

	private fun matchesAt(text: String, offset: Int, needle: String): Boolean {
		val actual = text.substring(offset).replace(WHITESPACE, " ").trimStart()
		return actual.startsWith(needle)
	}

	/** Index in [text] of [needle] compared with whitespace collapsed to single spaces; -1 when absent. */
	private fun normalizedIndexOf(text: String, needle: String): Int {
		val map = IntArray(text.length)
		val collapsed = StringBuilder(text.length)
		var lastSpace = false
		for (i in text.indices) {
			val c = text[i]
			val space = c.isWhitespace()
			if (space) {
				if (!lastSpace) {
					map[collapsed.length] = i
					collapsed.append(' ')
				}
			} else {
				map[collapsed.length] = i
				collapsed.append(c)
			}
			lastSpace = space
		}
		val pos = collapsed.indexOf(needle)
		if (pos < 0 || pos >= text.length) return -1
		return map[pos]
	}
}
