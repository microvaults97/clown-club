package com.ladmoqo4.tagvun.presentation.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ladmoqo4.tagvun.R
import com.ladmoqo4.tagvun.core.di.AppViewModelFactory
import com.ladmoqo4.tagvun.core.theme.Amethyst
import com.ladmoqo4.tagvun.core.theme.BgDeep
import com.ladmoqo4.tagvun.core.theme.BgMid
import com.ladmoqo4.tagvun.core.theme.Lilac
import com.ladmoqo4.tagvun.core.theme.SurfaceGlass
import com.ladmoqo4.tagvun.core.theme.SurfaceMuted
import com.ladmoqo4.tagvun.core.theme.TextDim
import com.ladmoqo4.tagvun.core.theme.TextPrimary
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.ui.AppBackdrop

@Composable
fun SplashRoute(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory.factory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    LaunchedEffect(finished) {
        if (finished) onFinished()
    }
    SplashScreen()
}

@Composable
fun SplashScreen() {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val transition = rememberInfiniteTransition(label = "splash")
    val ringOuter by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing)),
        label = "ringOuter"
    )
    val ringMid by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(17000, easing = LinearEasing)),
        label = "ringMid"
    )
    val ringInner by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(23000, easing = LinearEasing)),
        label = "ringInner"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            tween(2600, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "breathe"
    )

    AppBackdrop(
        overlay = listOf(
            BgDeep.copy(alpha = 0.94f),
            BgMid.copy(alpha = 0.90f),
            BgDeep.copy(alpha = 0.97f)
        ),
        bloom = Amethyst.copy(alpha = 0.12f),
        bloomRadius = 420f,
        bloomCenterRatio = 0.42f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visible = entered,
                enter = scaleIn(
                    spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow)
                ) + fadeIn(tween(520))
            ) {
                Box(
                    modifier = Modifier.size(168.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rings = listOf(
                            Triple(ringOuter, 0.18f, 0f),
                            Triple(ringMid, 0.12f, 14f),
                            Triple(ringInner, 0.07f, 28f)
                        )
                        for (ring in rings) {
                            rotate(ring.first) {
                                drawRect(
                                    color = Lilac.copy(alpha = ring.second),
                                    topLeft = Offset(ring.third, ring.third),
                                    size = Size(
                                        size.width - ring.third * 2f,
                                        size.height - ring.third * 2f
                                    ),
                                    style = Stroke(width = 1.2.dp.toPx())
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .graphicsLayer {
                                scaleX = breathe
                                scaleY = breathe
                            }
                            .shadow(
                                elevation = 24.dp,
                                shape = RoundedCornerShape(28.dp),
                                ambientColor = Amethyst,
                                spotColor = Amethyst
                            )
                            .clip(RoundedCornerShape(28.dp))
                            .background(SurfaceGlass.copy(alpha = 0.72f))
                            .border(1.dp, Amethyst.copy(alpha = 0.35f), RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.logo),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(92.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(520, delayMillis = 180)) +
                    slideInVertically(tween(520, delayMillis = 180)) { it / 6 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.splash_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(44.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = Lilac,
                trackColor = SurfaceMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.splash_loading),
                style = MaterialTheme.typography.labelSmall,
                color = TextDim,
                textAlign = TextAlign.Center
            )
        }
    }
}
