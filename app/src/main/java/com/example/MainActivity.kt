package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.book.BookViewModel
import com.example.book.ui.BookReaderScreen
import com.example.ui.theme.ChakarFaqirBookTheme

class MainActivity : ComponentActivity() {
    private val bookViewModel: BookViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by bookViewModel.uiState.collectAsStateWithLifecycle()
            ChakarFaqirBookTheme(readingTheme = uiState.readingTheme) {
                BookReaderScreen(viewModel = bookViewModel)
            }
        }
    }
}
