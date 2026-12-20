package org.koitharu.kotatsu.core.model

import android.content.Context
import android.os.Build
import android.text.SpannableStringBuilder
import android.text.style.ImageSpan
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.text.inSpans
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.builtin.BuiltinSource
import org.koitharu.kotatsu.builtin.opds.OpdsSource
import org.koitharu.kotatsu.builtin.opds.OpdsSourceRegistry
import org.koitharu.kotatsu.core.media.MediaType
import org.koitharu.kotatsu.core.parser.external.ExternalMangaSource
import org.koitharu.kotatsu.core.util.ext.getDisplayName
import org.koitharu.kotatsu.jsext.JsItemType
import org.koitharu.kotatsu.jsext.repo.JsSourceRegistry
import org.koitharu.kotatsu.jsext.source.JsMangaSource
import org.koitharu.kotatsu.core.util.ext.toLocale
import org.koitharu.kotatsu.core.util.ext.toLocaleOrNull
import org.koitharu.kotatsu.parsers.model.ContentType
import org.koitharu.kotatsu.parsers.model.MangaParserSource
import org.koitharu.kotatsu.parsers.model.MangaSource
import org.koitharu.kotatsu.parsers.util.splitTwoParts
import java.util.Locale

data object LocalMangaSource : MangaSource {
	override val name = "LOCAL"
}

data object UnknownMangaSource : MangaSource {
	override val name = "UNKNOWN"
}

data object TestMangaSource : MangaSource {
	override val name = "TEST"
}

fun MangaSource(name: String?): MangaSource {
	when (name ?: return UnknownMangaSource) {
		UnknownMangaSource.name -> return UnknownMangaSource
		LocalMangaSource.name -> return LocalMangaSource
		TestMangaSource.name -> return TestMangaSource
	}
	if (name.startsWith("content:")) {
		val parts = name.substringAfter(':').splitTwoParts('/') ?: return UnknownMangaSource
		return ExternalMangaSource(packageName = parts.first, authority = parts.second)
	}
	OpdsSourceRegistry.fromName(name)?.let { return it }
	BuiltinSource.fromName(name)?.let { return it }
	JsMangaSource.fromName(name)?.let { return it }
	MangaParserSource.entries.forEach {
		if (it.name == name) return it
	}
	// A parser that shipped before but was removed upstream: keep the stored id instead of losing it.
	// Checked after the live parsers so a reintroduced source wins over its retired entry.
	if (RetiredSources.isRetired(name)) return RetiredMangaSource(name)
	// Imported from Mangayomi without its extension: keep the name so the title can still be moved later.
	if (MissingExtensionSource.isMissingExtensionName(name)) return MissingExtensionSource(name)
	return UnknownMangaSource
}

fun Collection<String>.toMangaSources() = map(::MangaSource)

fun MangaSource.isNsfw(): Boolean = when (this) {
	is MangaSourceInfo -> mangaSource.isNsfw()
	is MangaParserSource -> contentType == ContentType.HENTAI
	is RetiredMangaSource -> isNsfw
	is JsMangaSource -> JsSourceRegistry.get(id)?.isNsfw == true
	else -> false
}

@get:StringRes
val ContentType.titleResId
	get() = when (this) {
		ContentType.MANGA -> R.string.content_type_manga
		ContentType.HENTAI -> R.string.content_type_hentai
		ContentType.COMICS -> R.string.content_type_comics
		ContentType.OTHER -> R.string.content_type_other
		ContentType.MANHWA -> R.string.content_type_manhwa
		ContentType.MANHUA -> R.string.content_type_manhua
		ContentType.NOVEL -> R.string.content_type_novel
		ContentType.BOOK -> R.string.content_type_book
		ContentType.ONE_SHOT -> R.string.content_type_one_shot
		ContentType.DOUJINSHI -> R.string.content_type_doujinshi
		ContentType.IMAGE_SET -> R.string.content_type_image_set
		ContentType.ARTIST_CG -> R.string.content_type_artist_cg
		ContentType.GAME_CG -> R.string.content_type_game_cg
	}

tailrec fun MangaSource.unwrap(): MangaSource = if (this is MangaSourceInfo) {
	mangaSource.unwrap()
} else {
	this
}

fun MangaSource.getLocale(): Locale? = when (val source = unwrap()) {
	is MangaParserSource -> source.locale.toLocaleOrNull()
	is BuiltinSource -> if (source == BuiltinSource.GUTENBERG || source == BuiltinSource.IA_BOOKS || source == BuiltinSource.OPEN_LIBRARY || source == BuiltinSource.AO3 || source == BuiltinSource.ROYAL_ROAD || source == BuiltinSource.SCRIBBLE_HUB || source == BuiltinSource.LIBRIVOX || source == BuiltinSource.WIKISOURCE) java.util.Locale.ENGLISH else null
	is JsMangaSource -> JsSourceRegistry.get(source.id)?.lang
		?.takeUnless { it.isBlank() || it == "all" }
		?.toLocaleOrNull()
	else -> null
}

fun MangaSource.getSummary(context: Context): String? = when (val source = unwrap()) {
	is MangaParserSource -> {
		val type = context.getString(source.contentType.titleResId)
		val locale = source.locale.toLocale().getDisplayName(context)
		context.getString(R.string.source_summary_pattern, type, locale)
	}

	is RetiredMangaSource -> context.getString(R.string.source_retired_summary)
	is MissingExtensionSource -> context.getString(R.string.source_missing_extension_summary)
	is OpdsSource -> context.getString(R.string.media_type_book)
	is BuiltinSource -> context.getString(when (source.type) {
		MediaType.MANGA -> R.string.media_type_manga
		MediaType.BOOK -> R.string.media_type_book
		MediaType.VIDEO -> R.string.media_type_video
		MediaType.AUDIO -> R.string.media_type_audio
	})
	is ExternalMangaSource -> context.getString(R.string.external_source)

	is JsMangaSource -> JsSourceRegistry.get(source.id)?.let { e ->
		listOf(
			context.getString(
				when (e.itemType) {
					JsItemType.MANGA -> R.string.media_type_manga
					JsItemType.NOVEL -> R.string.media_type_book
					JsItemType.ANIME -> R.string.media_type_video
				},
			),
			e.lang,
		).filter { it.isNotEmpty() }.joinToString(" · ")
	}

	else -> null
}

fun MangaSource.getTitle(context: Context): String = when (val source = unwrap()) {
	is MangaParserSource -> source.title
	is RetiredMangaSource -> context.getString(R.string.source_retired_title, source.formerTitle)
	is MissingExtensionSource -> context.getString(R.string.source_missing_extension_title, source.displayName)
	is OpdsSource -> source.url
	is BuiltinSource -> source.title
	LocalMangaSource -> context.getString(R.string.local_storage)
	TestMangaSource -> context.getString(R.string.test_parser)
	is ExternalMangaSource -> source.resolveName(context)
	is JsMangaSource -> JsSourceRegistry.get(source.id)?.name ?: context.getString(R.string.unknown)
	else -> context.getString(R.string.unknown)
}

fun SpannableStringBuilder.appendIcon(textView: TextView, @DrawableRes resId: Int): SpannableStringBuilder {
	val icon = ContextCompat.getDrawable(textView.context, resId) ?: return this
	icon.setTintList(textView.textColors)
	val size = textView.lineHeight
	icon.setBounds(0, 0, size, size)
	val alignment = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
		ImageSpan.ALIGN_CENTER
	} else {
		ImageSpan.ALIGN_BOTTOM
	}
	return inSpans(ImageSpan(icon, alignment)) { append(' ') }
}
