package com.ladmoqo4.tagvun.presentation.gameover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.ladmoqo4.tagvun.core.theme.FlawCrimson
import com.ladmoqo4.tagvun.core.theme.Lilac
import com.ladmoqo4.tagvun.core.theme.SurfaceMuted
import com.ladmoqo4.tagvun.core.theme.TextPrimary
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.ui.AppBackdrop
import com.ladmoqo4.tagvun.core.ui.GlassPanel
import com.ladmoqo4.tagvun.core.ui.PrimaryButton
import com.ladmoqo4.tagvun.core.ui.SecondaryButton
import com.ladmoqo4.tagvun.core.util.formatCarat
import com.ladmoqo4.tagvun.core.util.formatGrouped
import com.ladmoqo4.tagvun.core.util.formatMultiplier
import com.ladmoqo4.tagvun.domain.model.Outcome
import com.ladmoqo4.tagvun.domain.model.RoundResult

@Composable
fun GameOverRoute(
    result: RoundResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit,
    onCollection: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory.factory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(result) {
        gameOverViewModel.present(result)
    }
    GameOverScreen(
        result = result,
        dustTotal = state.dustTotal,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu,
        onCollection = onCollection
    )
}

@Composable
fun GameOverScreen(
    result: RoundResult,
    dustTotal: Int,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit,
    onCollection: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    var payoutTarget by remember { mutableIntStateOf(0) }
    LaunchedEffect(result) {
        entered = true
        payoutTarget = result.dust
    }
    val payout by animateIntAsState(
        targetValue = payoutTarget,
        animationSpec = tween(650),
        label = "payout"
    )
    val shattered = result.outcome == Outcome.SHATTERED
    val accent = when (result.outcome) {
        Outcome.APPRAISED -> AppraisalGold
        Outcome.UNCUT -> Lilac
        Outcome.SHATTERED -> FlawCrimson
    }
    val title = when (result.outcome) {
        Outcome.APPRAISED -> stringResource(R.string.verdict_appraised)
        Outcome.UNCUT -> stringResource(R.string.verdict_uncut)
        Outcome.SHATTERED -> stringResource(R.string.verdict_shattered)
    }
    val subtitle = if (shattered) {
        stringResource(R.string.verdict_fracture)
    } else {
        stringResource(R.string.fmt_facets_of, result.facets, result.targetFacets)
    }

    AppBackdrop(
        overlay = if (shattered) {
            listOf(
                Color(0xFF2A1119).copy(alpha = 0.86f),
                BgDeep.copy(alpha = 0.96f)
            )
        } else {
            listOf(
                Color(0xFF1A1630).copy(alpha = 0.86f),
                BgDeep.copy(alpha = 0.94f)
            )
        },
        bloom = accent.copy(alpha = 0.18f),
        bloomRadius = 560f,
        bloomCenterRatio = 0.30f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                color = accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedVisibility(
                visible = entered,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) +
                    fadeIn(tween(320))
            ) {
                GlassPanel(
                    corner = 22.dp,
                    elevation = 16.dp,
                    borderColor = accent.copy(alpha = 0.35f),
                    shadowTint = accent
                ) {
                    Image(
                        painter = painterResource(
                            if (shattered) R.drawable.sprite_4 else R.drawable.sprite_2
                        ),
                        contentDescription = stringResource(
                            if (shattered) R.string.cd_shards else R.string.cd_gem
                        ),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(86.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AppraisalRow(
                        label = stringResource(R.string.label_carat),
                        value = formatCarat(result.carat)
                    )
                    AppraisalRow(
                        label = stringResource(R.string.label_clarity),
                        value = stringResource(R.string.fmt_percent, result.clarity)
                    )
                    AppraisalRow(
                        label = stringResource(R.string.label_symmetry),
                        value = stringResource(
                            R.string.fmt_symmetry,
                            formatMultiplier(result.symmetry)
                        )
                    )
                    AppraisalRow(
                        label = stringResource(R.string.label_facets),
                        value = result.facets.toString()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(SurfaceMuted)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.fmt_payout, formatGrouped(payout)),
                        style = MaterialTheme.typography.headlineMedium,
                        color = accent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (result.duplicate) {
                        Text(
                            text = stringResource(R.string.fmt_duplicate),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = stringResource(R.string.fmt_dust, formatGrouped(dustTotal)),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (result.gemAwarded) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Amethyst.copy(alpha = 0.18f))
                        .border(1.dp, Lilac.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Lilac)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(
                            R.string.fmt_vault_added,
                            stringResource(result.gemNameRes)
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            PrimaryButton(
                text = stringResource(R.string.cta_again),
                onClick = onPlayAgain,
                height = 60.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_menu),
                    onClick = onMenu,
                    leadingIcon = R.drawable.icon_home,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_collection),
                    onClick = onCollection,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AppraisalRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary
        )
    }
}
