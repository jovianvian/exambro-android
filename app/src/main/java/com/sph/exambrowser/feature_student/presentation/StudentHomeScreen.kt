package com.sph.exambrowser.feature_student.presentation

import androidx.compose.runtime.Composable
import com.sph.exambrowser.core.PlaceholderScaffold

@Composable
fun StudentHomeScreen(onOpenExam: () -> Unit) {
    PlaceholderScaffold(
        title = "Student Home",
        subtitle = "Open Moodle course and start exam flow.",
        actionLabel = "Open Exam Browser",
        onAction = onOpenExam,
    )
}

