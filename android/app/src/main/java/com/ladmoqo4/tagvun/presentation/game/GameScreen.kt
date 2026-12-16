package com.ladmoqo4.tagvun.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ladmoqo4.tagvun.R
import com.ladmoqo4.tagvun.core.config.GameConfig
import com.ladmoqo4.tagvun.core.di.AppViewModelFactory
import com.ladmoqo4.tagvun.core.theme.Amethyst
import com.ladmoqo4.tagvun.core.theme.AppraisalGold
import com.ladmoqo4.tagvun.core.theme.BgDeep
import com.ladmoqo4.tagvun.core.theme.BgMid
import com.ladmoqo4.tagvun.core.theme.BgVeil
import com.ladmoqo4.tagvun.core.theme.BorderSoft
import com.ladmoqo4.tagvun.core.theme.FlawCrimson
import com.ladmoqo4.tagvun.core.theme.Lilac
import com.ladmoqo4.tagvun.core.theme.SafeGreen
import com.ladmoqo4.tagvun.core.theme.SurfaceGlass
import com.ladmoqo4.tagvun.core.theme.SurfaceMuted
import com.ladmoqo4.tagvun.core.theme.SurfaceRaised
import com.ladmoqo4.tagvun.core.theme.TextMuted
import com.ladmoqo4.tagvun.core.theme.TextPrimary
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.ui.AppBackdrop
import com.ladmoqo4.tagvun.core.ui.PrimaryButton
import com.ladmoqo4.tagvun.core.ui.StatCard
import com.ladmoqo4.tagvun.core.ui.StressBar
import com.ladmoqo4.tagvun.core.util.formatCarat
import com.ladmoqo4.tagvun.core.util.formatSigned
import com.ladmoqo4.tagvun.domain.model.RoundResult
import com.ladmoqo4.tagvun.presentation.dialog.ConfirmCutDialog
import com.ladmoqo4.tagvun.presentation.dialog.PauseDialog
import kotlin.math.floor

@Composable
fun GameRoute(
    roundId: Long,
    onGameOver: (RoundResult) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = AppViewModelFactory.factory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(roundId) {
        gameViewModel.prepare(roundId)
    }
    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onGameOver(event.result)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameScreen(
        state = state,
        onRotate = gameViewModel::rotate,
        onPlane = gameViewModel::nextPlane,
        onInspect = gameViewModel::inspect,
        onCut = gameViewModel::cut,
        onConfirmCut = gameViewModel::confirmCut,
        onCancelCut = gameViewModel::cancelCut,
        onPause = gameViewModel::pause,
        onResume = gameViewModel::resume,
        onMenu = onMenu
    )
}

@Composable
fun GameScreen(
    state: GameUiState,
    onRotate: () -> Unit,
    onPlane: () -> Unit,
    onInspect: () -> Unit,
    onCut: () -> Unit,
    onConfirmCut: () -> Unit,
    onCancelCut: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    val previewText = stringResource(
        R.string.fmt_preview,
        state.preview.cellsRemoved,
        state.preview.flawsRemoved,
        formatSigned(state.preview.stressDelta)
    )
    AppBackdrop(
        overlay = listOf(
            BgVeil.copy(alpha = 0.86f),
            BgMid.copy(alpha = 0.74f),
            BgDeep.copy(alpha = 0.92f)
        ),
        bloom = Amethyst.copy(alpha = 0.14f),
        bloomRadius = 520f,
        bloomCenterRatio = 0.40f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(
                target = stringResource(R.string.fmt_target, state.targetFacets),
                rough = if (state.gemNameRes != 0) {
                    stringResource(R.string.fmt_rough, stringResource(state.gemNameRes))
                } else {
                    ""
                },
                onMenu = onMenu,
                onPause = onPause
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val frameDp = (GameConfig.BOARD_PAD_DP + GameConfig.BOARD_BORDER_DP).dp
                    val available = minOf(maxWidth - 32.dp, maxHeight - 40.dp)
                    val limit = minOf(available, GameConfig.BOARD_MAX_DP.dp)
                        .coerceAtLeast(160.dp)
                    val cellDp = floor(((limit - frameDp * 2).value) / GameConfig.GRID_SIZE).dp
                    val boardDp = cellDp * GameConfig.GRID_SIZE + frameDp * 2
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        StoneBoard(state = state, boardSize = boardDp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.hint_controls),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            StatStrip(state = state)

            ControlPanel(
                state = state,
                previewText = previewText,
                onRotate = onRotate,
                onPlane = onPlane,
                onInspect = onInspect,
                onCut = onCut
            )
        }
    }

    if (state.paused && state.phase != GamePhase.ENDED) {
        PauseDialog(
            detail = stringResource(R.string.fmt_target, state.targetFacets),
            onResume = onResume,
            onMenu = onMenu
        )
    }
    if (state.confirmPending) {
        ConfirmCutDialog(
            projectedStress = state.projectedStress,
            preview = previewText,
            onConfirm = onConfirmCut,
            onCancel = onCancelCut
        )
    }
}

@Composable
private fun GameHeader(
    target: String,
    rough: String,
    onMenu: () -> Unit,
    onPause: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceGlass.copy(alpha = 0.70f))
                .clickable(onClick = onMenu)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.icon_home),
                contentDescription = stringResource(R.string.cd_menu),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.cta_menu),
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = target,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1
            )
            Text(
                text = rough,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceGlass.copy(alpha = 0.70f))
                .clickable(onClick = onPause),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun StatStrip(state: GameUiState) {
    val stressDescription = stringResource(R.string.fmt_stress_state, state.stress)
    val stressTone = when {
        state.stress >= 85 -> FlawCrimson
        state.stress >= 50 -> AppraisalGold
        else -> SafeGreen
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                label = stringResource(R.string.label_carat),
                value = formatCarat(state.carat),
                accent = Lilac,
                compact = true,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = stringResource(R.string.label_clarity),
                value = stringResource(R.string.fmt_percent, state.clarity),
                accent = AppraisalGold,
                compact = true,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = stringResource(R.string.label_stress),
                value = state.stress.toString(),
                accent = stressTone,
                compact = true,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = stringResource(R.string.label_cuts),
                value = state.cutsLeft.toString(),
                accent = Amethyst,
                compact = true,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        StressBar(value = state.stress, description = stressDescription)
    }
}

@Composable
private fun ControlPanel(
    state: GameUiState,
    previewText: String,
    onRotate: () -> Unit,
    onPlane: () -> Unit,
    onInspect: () -> Unit,
    onCut: () -> Unit
) {
    val noCharges = stringResource(R.string.state_no_charges)
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(shape)
            .background(BgMid.copy(alpha = 0.94f))
            .border(1.dp, BorderSoft, shape)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ControlButton(
                text = stringResource(R.string.cta_rotate),
                enabled = state.controlsEnabled,
                onClick = onRotate,
                modifier = Modifier.weight(1f)
            )
            ControlButton(
                text = stringResource(R.string.cta_plane),
                enabled = state.controlsEnabled && state.planes.size > 1,
                onClick = onPlane,
                modifier = Modifier.weight(1f)
            )
            ControlButton(
                text = stringResource(R.string.fmt_inspect, state.inspectCharges),
                enabled = state.controlsEnabled && state.inspectCharges > 0,
                onClick = onInspect,
                description = if (state.inspectCharges > 0) null else noCharges,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(SurfaceRaised.copy(alpha = 0.80f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = previewText,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        PrimaryButton(
            text = stringResource(R.string.cta_cut),
            onClick = onCut,
            enabled = state.controlsEnabled && state.preview.cellsRemoved > 0,
            height = 62.dp,
            corner = 20.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ControlButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null
) {
    val base = modifier.height(48.dp)
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (enabled) BorderSoft else SurfaceMuted),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SurfaceGlass.copy(alpha = 0.70f),
            contentColor = TextPrimary,
            disabledContainerColor = SurfaceMuted.copy(alpha = 0.60f),
            disabledContentColor = TextMuted
        ),
        modifier = if (description != null) {
            base.semantics { stateDescription = description }
        } else {
            base
        }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) TextPrimary else TextMuted,
            maxLines = 1
        )
    }
}
