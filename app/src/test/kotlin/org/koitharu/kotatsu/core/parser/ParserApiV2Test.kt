package org.koitharu.kotatsu.core.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.koitharu.kotatsu.core.media.MediaType
import org.koitharu.kotatsu.core.media.toMediaType
import org.koitharu.kotatsu.core.model.MangaSource
import org.koitharu.kotatsu.core.model.RetiredMangaSource
import org.koitharu.kotatsu.parsers.ParsersApi
import org.koitharu.kotatsu.parsers.core.ParsersBundleImpl
import org.koitharu.kotatsu.parsers.model.ContentType
import org.koitharu.kotatsu.parsers.model.MangaParserSource
import org.koitharu.kotatsu.parsers.model.ParserMangaSource

/** Guards the parsers contract v2 integration (book/novel content types, source ids of older pins). */
class ParserApiV2Test {

	private fun idsOf(resource: String): List<String> = requireNotNull(
		javaClass.getResourceAsStream(resource),
	).bufferedReader().readLines().map { it.trim() }.filter { it.isNotEmpty() }

	@Test
	fun bundleImplementsContractVersion2() {
		assertEquals(2, ParsersApi.VERSION)
		assertEquals(ParsersApi.VERSION, ParsersBundleImpl.apiVersion)
		assertTrue(ParsersBundleImpl.revision.isNotBlank())
		assertTrue(ParsersBundleImpl.sources.isNotEmpty())
	}

	@Test
	fun bookAndNovelContentTypesRouteToBookReader() {
		assertEquals(MediaType.BOOK, ContentType.NOVEL.toMediaType())
		assertEquals(MediaType.BOOK, ContentType.BOOK.toMediaType())
	}

	@Test
	fun textSourcesDeclareNovelOrBook() {
		val byName: Map<String, ParserMangaSource> = ParsersBundleImpl.sources.associateBy { it.name }
		for (id in listOf("ANNAS_ARCHIVE", "WELIB", "ZLIBRARY", "LIBGEN")) {
			assertEquals("content type of $id", ContentType.BOOK, byName.getValue(id).contentType)
		}
		for (id in listOf("NOVELPING", "NOVELARCHIVE", "CHIKARI_NOVELS", "ASURASCANS_NOVELS", "FENRIR_REALM")) {
			assertEquals("content type of $id", ContentType.NOVEL, byName.getValue(id).contentType)
		}
	}

	@Test
	fun everySourceOfThePreviousPinStillResolves() {
		val unresolved = idsOf("/sources/parser_ids_8e4b04f3df.txt").filter { id ->
			val source = MangaSource(id)
			source.name != id || (source !is MangaParserSource && source !is RetiredMangaSource)
		}
		assertTrue("ids that no longer resolve: $unresolved", unresolved.isEmpty())
	}

	@Test
	fun liveSourceIdsMatchThePinnedParserJar() {
		val expected = idsOf("/sources/parser_ids_c3b54f97f4.txt").toSet()
		val live = MangaParserSource.entries.mapTo(HashSet()) { it.name }
		assertEquals(expected, live)
	}

	@Test
	fun everyBundleSourceCanBeFoundByName() {
		for (source in ParsersBundleImpl.sources) {
			assertNotNull(source.name, ParsersBundleImpl.findSource(source.name))
		}
	}
}
