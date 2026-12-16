package com.ladmoqo4.tagvun.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.ladmoqo4.tagvun.core.theme.AppraisalGold
import com.ladmoqo4.tagvun.core.theme.FlawCrimson
import com.ladmoqo4.tagvun.core.theme.SafeGreen
import com.ladmoqo4.tagvun.core.theme.SurfaceMuted

@Composable
fun StressBar(
    value: Int,
    description: String,
    modifier: Modifier = Modifier
) {
    val target = (value.coerceIn(0, 100)) / 100f
    val fill by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "stress"
    )
    val tone = when {
        value >= 85 -> FlawCrimson
        value >= 50 -> AppraisalGold
        else -> SafeGreen
    }
    val tint by animateColorAsState(targetValue = tone, animationSpec = tween(300), label = "tone")
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(SurfaceMuted)
            .semantics {
                liveRegion = LiveRegionMode.Polite
                stateDescription = description
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fill)
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(Brush.horizontalGradient(listOf(tint.copy(alpha = 0.65f), tint)))
        )
    }
}
