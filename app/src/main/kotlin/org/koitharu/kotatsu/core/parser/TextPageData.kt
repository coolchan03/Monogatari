package org.koitharu.kotatsu.core.parser

import okio.ByteString.Companion.decodeBase64

/**
 * Decodes the chapter body a text parser returns from [org.koitharu.kotatsu.parsers.MangaParser.getPageUrl].
 *
 * Parsers contract v2 (see kotatsu-parsers-redo docs/TEXT_SOURCES.md): a text source returns exactly one
 * [org.koitharu.kotatsu.parsers.model.MangaPage] per chapter, and `getPageUrl` returns the sanitized chapter
 * body HTML as `data:text/html;charset=utf-8;base64,<base64 of the UTF-8 HTML>`. The chapter text is never
 * stored inside the page object.
 */
object TextPageData {

	private const val DATA_PREFIX = "data:"
	private const val BASE64_MARKER = ";base64,"

	/** True when [url] is a `data:` URL, whatever its media type. */
	fun isDataUrl(url: String): Boolean = url.startsWith(DATA_PREFIX, ignoreCase = true)

	/**
	 * Returns the decoded HTML for a text page URL, or null when [url] is not a well formed data URL.
	 * Percent-encoded (non-base64) data URLs are decoded too, so a parser that encodes its HTML another
	 * way still opens.
	 */
	fun decode(url: String): String? {
		if (!isDataUrl(url)) return null
		val headerEnd = url.indexOf(',')
		if (headerEnd < 0) return null
		val header = url.substring(DATA_PREFIX.length, headerEnd)
		val payload = url.substring(headerEnd + 1)
		val base64Index = header.indexOf(";base64", ignoreCase = true)
		return if (base64Index >= 0) {
			payload.trim().decodeBase64()?.utf8()
		} else {
			percentDecode(payload)
		}
	}

	private fun percentDecode(value: String): String? {
		if ('%' !in value) return value
		val bytes = java.io.ByteArrayOutputStream(value.length)
		var i = 0
		while (i < value.length) {
			val c = value[i]
			if (c == '%' && i + 2 < value.length) {
				val hex = value.substring(i + 1, i + 3).toIntOrNull(16) ?: return null
				bytes.write(hex)
				i += 3
			} else {
				val encoded = c.toString().toByteArray(Charsets.UTF_8)
				bytes.write(encoded, 0, encoded.size)
				i++
			}
		}
		return bytes.toByteArray().toString(Charsets.UTF_8)
	}
}
