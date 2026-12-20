package org.koitharu.kotatsu.core.media

import org.koitharu.kotatsu.core.ui.MonogatariChrome
import org.koitharu.kotatsu.core.ui.setMonogatariContent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Html
import android.speech.tts.TextToSpeech
import android.view.KeyEvent
import android.view.Menu
import android.view.View
import android.view.MenuItem
import java.util.Locale
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.koitharu.kotatsu.stats.activity.ReadingTimer
import java.io.File

/**
 * Offline text and HTML reader with a saved reading position.
 *
 * The position is stored as a text anchor (paragraph + character offset + surrounding snippet) next to the
 * legacy pixel offset and scroll fraction, so the same sentence is restored after font, width or screen
 * changes. The fraction is the fallback when the text itself changed.
 */
class LocalTextReaderActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_FILE = "local_book_file"
        private const val AUTOSAVE_INTERVAL_MS = 15_000L
        private const val SCROLL_DEBOUNCE_MS = 800L
    }

    private lateinit var scroll: ScrollView
    private lateinit var text: TextView
    private var book: File? = null
    private var tts: TextToSpeech? = null
    private var spokenParagraphs = emptyList<String>()
    private var paragraphIndex = 0
    private var ttsReady = false
    private var speechGeneration = 0
    private var sleepEndAt = Long.MAX_VALUE
    private var lastSavedAnchor: String? = null
    private val readingTimer by lazy { ReadingTimer(this) }
    private val handler = Handler(Looper.getMainLooper())
    private val periodicSave = object : Runnable {
        override fun run() {
            savePosition()
            handler.postDelayed(this, AUTOSAVE_INTERVAL_MS)
        }
    }
    private val debouncedSave = Runnable { savePosition() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val path = intent.getStringExtra(EXTRA_FILE) ?: run { finish(); return }
        val root = File(filesDir, "imported-books").canonicalFile
        val file = File(path).canonicalFile
        if (file.parentFile != root || !file.isFile) { finish(); return }
        book = file
        title = file.name.substringAfter('-', file.name)
        text = TextView(this).apply {
            val d = resources.displayMetrics.density
            setPadding((20 * d).toInt(), (16 * d).toInt(), (20 * d).toInt(), (32 * d).toInt())
            textSize = 18f
            setTextIsSelectable(true)
        }
        // Focusable so Page Up/Down, Space and arrow keys scroll on keyboards (tablets, ChromeOS, laptops).
        scroll = ScrollView(this).apply { addView(text); isFocusable = true; isFocusableInTouchMode = false }
        setMonogatariContent(scroll, MonogatariChrome.TEXT_MAX_WIDTH_DP)
        try {
            if (file.length() > 8L * 1024 * 1024) error("Text file is too large for this reader")
            val contents = file.readText()
            val readable = if (file.extension.lowercase() in setOf("html", "htm", "xhtml"))
                Html.fromHtml(contents, Html.FROM_HTML_MODE_COMPACT).toString() else contents
            spokenParagraphs = readable.split(Regex("\\n\\s*\\n")).map { it.trim() }
                .filter { it.isNotEmpty() }.take(2000)
            tts = TextToSpeech(this) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) tts?.language = Locale.getDefault()
            }
            text.text = readable
            val prefs = getSharedPreferences("book_scroll", MODE_PRIVATE)
            val y = prefs.getInt(file.name, 0)
            val fraction = prefs.getFloat("${file.name}#fraction", -1f)
            val anchor = ReadingAnchor.parse(prefs.getString("${file.name}#anchor", null))
            lastSavedAnchor = prefs.getString("${file.name}#anchor", null)
            // The anchor survives font, margin and screen changes; the fraction survives layout changes for
            // older saves, and the pixel offset is the last resort for saves that have neither.
            scroll.post {
                val offset = anchor?.let { TextAnchorResolver.resolve(readable, it) }
                when {
                    offset != null -> scrollToCharOffset(offset)
                    fraction >= 0f -> scroll.scrollTo(0, ReadingScrollPosition.offset(fraction, text.height, scroll.height))
                    else -> scroll.scrollTo(0, y)
                }
            }
            scroll.setOnScrollChangeListener { _, _, _, _, _ ->
                handler.removeCallbacks(debouncedSave)
                handler.postDelayed(debouncedSave, SCROLL_DEBOUNCE_MS)
            }
        } catch (error: Exception) {
            text.text = "Unable to read book: ${error.message}"
        }
    }

    /** Places the top of the viewport at the line that holds [charOffset], with a small readable lead-in. */
    private fun scrollToCharOffset(charOffset: Int) {
        val layout = text.layout ?: return
        val line = layout.getLineForOffset(charOffset.coerceIn(0, text.text.length))
        val lineHeight = (layout.getLineBottom(line) - layout.getLineTop(line)).coerceAtLeast(1)
        val y = (layout.getLineTop(line) - lineHeight / 3).coerceAtLeast(0)
        scroll.scrollTo(0, y)
    }

    /** Current reading position, or null before the first layout pass. */
    private fun captureAnchor(): ReadingAnchor? {
        val file = book ?: return null
        if (::text.isInitialized.not() || text.height == 0) return null
        val content = text.text?.toString() ?: return null
        if (content.isEmpty()) return null
        val layout = text.layout ?: return null
        val line = layout.getLineForVertical(scroll.scrollY.coerceAtLeast(0))
        val charOffset = layout.getLineStart(line).coerceIn(0, content.length)
        val (paragraph, inner) = TextAnchorResolver.locate(content, charOffset)
        return ReadingAnchor(
            bookId = file.name,
            chapterId = "0",
            paragraphIndex = paragraph,
            charOffset = inner,
            anchorText = TextAnchorResolver.snippet(content, charOffset),
            fraction = ReadingScrollPosition.fraction(
                scroll.scrollY,
                text.height,
                scroll.height,
            ),
        )
    }

    /** Saves the position without writing when nothing moved. Safe to call from lifecycle and timer callbacks. */
    private fun savePosition() {
        val file = book ?: return
        if (!::scroll.isInitialized || (scroll.getChildAt(0)?.height ?: 0) == 0) return
        val anchor = captureAnchor() ?: return
        val serialized = anchor.serialize()
        val prefs = getSharedPreferences("book_scroll", MODE_PRIVATE)
        val editor = prefs.edit()
            .putInt(file.name, scroll.scrollY)
            .putFloat("${file.name}#fraction", anchor.fraction)
        if (serialized != lastSavedAnchor) {
            editor.putString("${file.name}#anchor", serialized)
            lastSavedAnchor = serialized
        }
        editor.apply()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_PAGE_DOWN, KeyEvent.KEYCODE_SPACE -> scroll.pageScroll(View.FOCUS_DOWN)
        KeyEvent.KEYCODE_PAGE_UP -> scroll.pageScroll(View.FOCUS_UP)
        KeyEvent.KEYCODE_MOVE_HOME -> scroll.fullScroll(View.FOCUS_UP)
        KeyEvent.KEYCODE_MOVE_END -> scroll.fullScroll(View.FOCUS_DOWN)
        else -> super.onKeyDown(keyCode, event)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(0, 6701, 0, "Read aloud / Stop").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER)
        menu.add(0, 6702, 1, "Sleep timer: 15 min")
        menu.add(0, 6703, 2, "Cancel sleep timer")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == 6702) {
            sleepEndAt = android.os.SystemClock.elapsedRealtime() + 15L * 60_000L
            return true
        }
        if (item.itemId == 6703) {
            sleepEndAt = Long.MAX_VALUE
            return true
        }
        if (item.itemId != 6701) return super.onOptionsItemSelected(item)
        val engine = tts ?: return true
        if (engine.isSpeaking) { speechGeneration++; engine.stop(); return true }
        if (!ttsReady || spokenParagraphs.isEmpty()) return true
        paragraphIndex = 0
        val generation = ++speechGeneration
        engine.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onError(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) {
                runOnUiThread {
                    if (generation != speechGeneration || isFinishing || isDestroyed) return@runOnUiThread
                    paragraphIndex++
                    if (paragraphIndex < spokenParagraphs.size &&
                        android.os.SystemClock.elapsedRealtime() < sleepEndAt) speakNext()
                }
            }
        })
        speakNext()
        return true
    }

    private fun speakNext() {
        if (android.os.SystemClock.elapsedRealtime() >= sleepEndAt) return
        tts?.speak(spokenParagraphs[paragraphIndex], TextToSpeech.QUEUE_FLUSH, null, "text-$paragraphIndex")
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        speechGeneration++
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        readingTimer.resume()
        handler.removeCallbacks(periodicSave)
        handler.postDelayed(periodicSave, AUTOSAVE_INTERVAL_MS)
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        readingTimer.interaction()
    }

    override fun onPause() {
        super.onPause()
        readingTimer.pause()
        // Before the first layout there is no real position yet; keep the saved one.
        if (::scroll.isInitialized && (scroll.getChildAt(0)?.height ?: 0) == 0) return
        savePosition()
    }

    override fun onStop() {
        handler.removeCallbacks(periodicSave)
        savePosition()
        super.onStop()
    }
}
