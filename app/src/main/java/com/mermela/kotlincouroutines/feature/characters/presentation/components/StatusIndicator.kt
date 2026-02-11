package com.mermela.kotlincouroutines.feature.characters.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mermela.kotlincouroutines.feature.characters.presentation.model.StatusColor

@Composable
fun StatusIndicator(statusColor: StatusColor, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(statusColor.toColor())
    )
}

private fun StatusColor.toColor(): Color = when (this) {
    StatusColor.GREEN -> Color(0xFF55CC44)
    StatusColor.RED -> Color(0xFFD63D2E)
    StatusColor.GRAY -> Color(0xFF9E9E9E)
}
