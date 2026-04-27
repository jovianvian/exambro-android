package com.sph.exambrowser.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sph.exambrowser.ui.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SphTopAppBar(
    title: String,
    subtitle: String? = null,
) {
    TopAppBar(
        title = {
            if (subtitle == null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                )
            } else {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = AppColors.TextSecondary,
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = AppColors.MaroonPrimary,
        ),
    )
}
