package com.ladmoqo4.tagvun.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.ladmoqo4.tagvun.R
import com.ladmoqo4.tagvun.core.theme.BgDeep

@Composable
fun AppBackdrop(
    overlay: List<Color>,
    modifier: Modifier = Modifier,
    bloom: Color = Color.Transparent,
    bloomRadius: Float = 760f,
    bloomCenterRatio: Float = 0.32f,
    facetPattern: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(overlay))
        )
        if (bloom != Color.Transparent) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(bloom, Color.Transparent),
                        center = Offset(size.width / 2f, size.height * bloomCenterRatio),
                        radius = bloomRadius
                    ),
                    radius = bloomRadius,
                    center = Offset(size.width / 2f, size.height * bloomCenterRatio)
                )
            }
        }
        if (facetPattern) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 54.dp.toPx()
                val stroke = 1.dp.toPx()
                var x = -size.height
                while (x < size.width + size.height) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.06f),
                        start = Offset(x, 0f),
                        end = Offset(x + size.height, size.height),
                        strokeWidth = stroke
                    )
                    x += step
                }
            }
        }
        content()
    }
}
