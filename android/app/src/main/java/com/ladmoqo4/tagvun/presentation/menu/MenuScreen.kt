package com.ladmoqo4.tagvun.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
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
import com.ladmoqo4.tagvun.core.theme.AppraisalGold
import com.ladmoqo4.tagvun.core.theme.BgDeep
import com.ladmoqo4.tagvun.core.theme.BgMid
import com.ladmoqo4.tagvun.core.theme.BgVeil
import com.ladmoqo4.tagvun.core.theme.BorderSoft
import com.ladmoqo4.tagvun.core.theme.Lilac
import com.ladmoqo4.tagvun.core.theme.SurfaceGlass
import com.ladmoqo4.tagvun.core.theme.SurfaceRaised
import com.ladmoqo4.tagvun.core.theme.TextPrimary
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.ui.AppBackdrop
import com.ladmoqo4.tagvun.core.ui.DustPill
import com.ladmoqo4.tagvun.core.ui.PrimaryButton
import com.ladmoqo4.tagvun.core.ui.SecondaryButton
import com.ladmoqo4.tagvun.core.ui.StatCard
import com.ladmoqo4.tagvun.core.util.formatGrouped
import com.ladmoqo4.tagvun.presentation.dialog.RulesDialog
import com.ladmoqo4.tagvun.presentation.dialog.SettingsDialog

@Composable
fun MenuRoute(
    onPlay: () -> Unit,
    onWorkshop: () -> Unit,
    onCollection: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory.factory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    MenuScreen(
        state = state,
        onPlay = onPlay,
        onWorkshop = onWorkshop,
        onCollection = onCollection,
        onRules = menuViewModel::openRules,
        onSettings = menuViewModel::openSettings,
        onDismissDialog = menuViewModel::closeDialog,
        onAssistMarkers = menuViewModel::setAssistMarkers,
        onPlaneGuides = menuViewModel::setPlaneGuides,
        onCutConfirm = menuViewModel::setCutConfirm
    )
}

@Composable
fun MenuScreen(
    state: MenuUiState,
    onPlay: () -> Unit,
    onWorkshop: () -> Unit,
    onCollection: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit,
    onDismissDialog: () -> Unit,
    onAssistMarkers: (Boolean) -> Unit,
    onPlaneGuides: (Boolean) -> Unit,
    onCutConfirm: (Boolean) -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val transition = rememberInfiniteTransition(label = "menu")
    val tilt by transition.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            tween(4200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "tilt"
    )
    val showStats = state.bestScore > 0

    AppBackdrop(
        overlay = listOf(
            BgVeil.copy(alpha = 0.82f),
            BgMid.copy(alpha = 0.68f),
            BgDeep.copy(alpha = 0.90f)
        ),
        bloom = Amethyst.copy(alpha = 0.20f),
        bloomRadius = 620f,
        bloomCenterRatio = 0.34f,
        facetPattern = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.weight(1f))
                DustPill(
                    text = stringResource(R.string.fmt_dust, formatGrouped(state.dust)),
                    dust = state.dust
                )
            }

            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 8 }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeroTile(
                        hint = stringResource(
                            R.string.fmt_next_rough,
                            stringResource(state.nextGemNameRes),
                            state.nextGemFacets
                        ),
                        tilt = tilt,
                        onPlay = onPlay,
                        modifier = Modifier
                            .weight(if (showStats) 0.62f else 1f)
                            .fillMaxHeight()
                    )
                    if (showStats) {
                        Column(
                            modifier = Modifier
                                .weight(0.38f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatCard(
                                label = stringResource(R.string.label_best),
                                value = formatGrouped(state.bestScore),
                                accent = Lilac,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                            StatCard(
                                label = stringResource(R.string.label_gems),
                                value = stringResource(
                                    R.string.fmt_counter,
                                    state.gemsOwned,
                                    state.gemsTotal
                                ),
                                accent = AppraisalGold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(300, delayMillis = 60)) +
                    slideInVertically(tween(300, delayMillis = 60)) { it / 8 }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoTile(
                        icon = R.drawable.sprite_3,
                        iconDescription = stringResource(R.string.cd_wheel),
                        caption = stringResource(R.string.cta_workshop),
                        subline = stringResource(
                            R.string.fmt_tool_line,
                            stringResource(state.toolNameRes),
                            state.toolCuts
                        ),
                        accent = Lilac,
                        onClick = onWorkshop,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    BentoTile(
                        icon = R.drawable.sprite_5,
                        iconDescription = stringResource(R.string.cd_loupe),
                        caption = stringResource(R.string.cta_collection),
                        subline = stringResource(
                            R.string.fmt_counter,
                            state.gemsOwned,
                            state.gemsTotal
                        ),
                        accent = AppraisalGold,
                        onClick = onCollection,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(300, delayMillis = 120)) +
                    slideInVertically(tween(300, delayMillis = 120)) { it / 8 }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.cta_rules),
                        onClick = onRules,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.cta_settings),
                        onClick = onSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }

    when (state.dialog) {
        MenuDialog.RULES -> RulesDialog(onDismiss = onDismissDialog)
        MenuDialog.SETTINGS -> SettingsDialog(
            settings = state.settings,
            onAssistMarkers = onAssistMarkers,
            onPlaneGuides = onPlaneGuides,
            onCutConfirm = onCutConfirm,
            onDismiss = onDismissDialog
        )

        MenuDialog.NONE -> Unit
    }
}

@Composable
private fun HeroTile(
    hint: String,
    tilt: Float,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .shadow(14.dp, shape, ambientColor = Amethyst, spotColor = Amethyst)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        SurfaceRaised.copy(alpha = 0.90f),
                        SurfaceGlass.copy(alpha = 0.86f)
                    )
                )
            )
            .border(1.dp, Amethyst.copy(alpha = 0.30f), shape)
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_2),
            contentDescription = stringResource(R.string.cd_gem),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-10).dp, y = 10.dp)
                .size(92.dp)
                .graphicsLayer { rotationZ = tilt }
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = hint,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            PrimaryButton(
                text = stringResource(R.string.cta_play),
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BentoTile(
    icon: Int,
    iconDescription: String,
    caption: String,
    subline: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(SurfaceRaised.copy(alpha = 0.84f))
            .border(1.dp, BorderSoft, shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = iconDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(42.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = caption,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = subline,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
