package com.sph.exambrowser.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.sph.exambrowser.app.navigation.AppNavGraph
import com.sph.exambrowser.core.security.ExamModeWindowHelper
import com.sph.exambrowser.feature_exam.domain.ExamModeManager
import com.sph.exambrowser.ui.theme.SphExamBrowserTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var examModeManager: ExamModeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                examModeManager.examModeActiveFlow.collect { isExamModeActive ->
                    ExamModeWindowHelper.applyExamMode(window, enabled = isExamModeActive)
                }
            }
        }

        setContent {
            SphExamBrowserTheme {
                AppNavGraph()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        lifecycleScope.launch {
            examModeManager.onAppBackgroundedWhileExamMode()
        }
    }

    override fun onPause() {
        super.onPause()
        lifecycleScope.launch {
            examModeManager.onAppMinimizedWhileExamMode()
        }
    }
}

