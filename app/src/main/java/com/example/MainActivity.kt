package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.StudyFocusProTheme
import com.studyfocuspro.StudyFocusApp
import com.studyfocuspro.presentation.StudyFocusViewModel
import com.studyfocuspro.presentation.navigation.StudyFocusNavHost

open class MainActivity : ComponentActivity() {

    private val viewModel: StudyFocusViewModel by viewModels {
        val app = applicationContext as StudyFocusApp
        StudyFocusViewModel.Factory(applicationContext, app.container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { view, windowInsets ->
            ViewCompat.onApplyWindowInsets(view, windowInsets)
        }
        setContent {
            val preferences by viewModel.preferencesState.collectAsStateWithLifecycle()
            StudyFocusProTheme(themeMode = preferences.darkModeMode) {
                StudyFocusNavHost(viewModel = viewModel)
            }
        }
    }
}
