package com.ladmoqo4.tagvun.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ladmoqo4.tagvun.core.theme.BorderSoft
import com.ladmoqo4.tagvun.core.theme.SurfaceGlass
import com.ladmoqo4.tagvun.core.theme.SurfaceRaised

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    elevation: Dp = 8.dp,
    borderColor: Color = BorderSoft,
    shadowTint: Color = Color.Black,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    Column(
        modifier = modifier
            .shadow(elevation, shape, ambientColor = shadowTint, spotColor = shadowTint)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        SurfaceRaised.copy(alpha = 0.92f),
                        SurfaceGlass.copy(alpha = 0.88f)
                    )
                )
            )
            .border(1.dp, borderColor, shape)
            .fillMaxWidth()
            .padding(contentPadding),
        content = content
    )
}
