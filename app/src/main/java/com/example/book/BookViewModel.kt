package com.example.book

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.ui.theme.BookReadingTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BookReaderUiState(
    val currentPageIndex: Int = 0,
    val totalPages: Int = BookContent.pages.size,
    val readingTheme: BookReadingTheme = BookReadingTheme.PAPER,
    val scriptStyle: UrduScriptStyle = UrduScriptStyle.NASTALIQ,
    val fontSizeSp: Float = 18f,
    val isChromeVisible: Boolean = true,
    val isSettingsOpen: Boolean = false,
    val isTocSheetOpen: Boolean = false
)

class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<BookReaderUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): BookReaderUiState {
        val savedPage = prefs.getInt(KEY_PAGE_INDEX, 0)
            .coerceIn(0, BookContent.pages.lastIndex)
        val savedThemeName = prefs.getString(KEY_THEME, BookReadingTheme.PAPER.name)
        val savedTheme = BookReadingTheme.entries.firstOrNull { it.name == savedThemeName }
            ?: BookReadingTheme.PAPER
        val savedScriptName = prefs.getString(KEY_SCRIPT, UrduScriptStyle.NASTALIQ.name)
        val savedScript = UrduScriptStyle.entries.firstOrNull { it.name == savedScriptName }
            ?: UrduScriptStyle.NASTALIQ
        val savedFontSize = prefs.getFloat(KEY_FONT_SIZE, 18f).coerceIn(15f, 26f)

        return BookReaderUiState(
            currentPageIndex = savedPage,
            readingTheme = savedTheme,
            scriptStyle = savedScript,
            fontSizeSp = savedFontSize
        )
    }

    fun onPageChanged(index: Int) {
        val clamped = index.coerceIn(0, BookContent.pages.lastIndex)
        if (_uiState.value.currentPageIndex != clamped) {
            _uiState.update { it.copy(currentPageIndex = clamped) }
            prefs.edit().putInt(KEY_PAGE_INDEX, clamped).apply()
        }
    }

    fun setReadingTheme(theme: BookReadingTheme) {
        _uiState.update { it.copy(readingTheme = theme) }
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }

    fun setScriptStyle(style: UrduScriptStyle) {
        _uiState.update { it.copy(scriptStyle = style) }
        prefs.edit().putString(KEY_SCRIPT, style.name).apply()
    }

    fun adjustFontSize(delta: Float) {
        val updated = (_uiState.value.fontSizeSp + delta).coerceIn(15f, 26f)
        _uiState.update { it.copy(fontSizeSp = updated) }
        prefs.edit().putFloat(KEY_FONT_SIZE, updated).apply()
    }

    fun setFontSize(sizeSp: Float) {
        val updated = sizeSp.coerceIn(15f, 26f)
        _uiState.update { it.copy(fontSizeSp = updated) }
        prefs.edit().putFloat(KEY_FONT_SIZE, updated).apply()
    }

    fun toggleChrome() {
        _uiState.update { it.copy(isChromeVisible = !it.isChromeVisible) }
    }

    fun setSettingsOpen(open: Boolean) {
        _uiState.update { it.copy(isSettingsOpen = open) }
    }

    fun setTocSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isTocSheetOpen = open) }
    }

    companion object {
        private const val PREFS_NAME = "chakar_faqir_book_prefs"
        private const val KEY_PAGE_INDEX = "page_index"
        private const val KEY_THEME = "reading_theme"
        private const val KEY_SCRIPT = "script_style"
        private const val KEY_FONT_SIZE = "font_size_sp"
    }
}
