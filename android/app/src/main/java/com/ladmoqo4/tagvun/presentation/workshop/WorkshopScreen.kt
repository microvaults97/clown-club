package com.ladmoqo4.tagvun.presentation.workshop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ladmoqo4.tagvun.R
import com.ladmoqo4.tagvun.core.di.AppViewModelFactory
import com.ladmoqo4.tagvun.core.theme.Amethyst
import com.ladmoqo4.tagvun.core.theme.AppraisalGold
import com.ladmoqo4.tagvun.core.theme.BorderSoft
import com.ladmoqo4.tagvun.core.theme.Lilac
import com.ladmoqo4.tagvun.core.theme.SurfaceGlass
import com.ladmoqo4.tagvun.core.theme.SurfaceMuted
import com.ladmoqo4.tagvun.core.theme.TextMuted
import com.ladmoqo4.tagvun.core.theme.TextPrimary
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.ui.DustPill
import com.ladmoqo4.tagvun.core.ui.ScreenScaffold
import com.ladmoqo4.tagvun.core.ui.SecondaryButton
import com.ladmoqo4.tagvun.core.util.formatGrouped

@Composable
fun WorkshopRoute(onMenu: () -> Unit) {
    val workshopViewModel: WorkshopViewModel = viewModel(factory = AppViewModelFactory.factory)
    val state by workshopViewModel.state.collectAsStateWithLifecycle()
    WorkshopScreen(
        state = state,
        onSelect = workshopViewModel::select,
        onUnlock = workshopViewModel::unlock,
        onMenu = onMenu
    )
}

@Composable
fun WorkshopScreen(
    state: WorkshopUiState,
    onSelect: (String) -> Unit,
    onUnlock: (String) -> Unit,
    onMenu: () -> Unit
) {
    ScreenScaffold(
        title = stringResource(R.string.workshop_title),
        badgeIcon = R.drawable.sprite_3,
        badgeDescription = stringResource(R.string.cd_wheel),
        trailing = {
            DustPill(
                text = stringResource(R.string.fmt_dust, formatGrouped(state.dust)),
                dust = state.dust
            )
        }
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (tool in state.tools) {
                ToolCard(
                    tool = tool,
                    onSelect = { onSelect(tool.id) },
                    onUnlock = { onUnlock(tool.id) }
                )
            }
            if (state.allUnlocked) {
                Text(
                    text = stringResource(R.string.empty_bench_complete),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                )
            }
        }
        SecondaryButton(
            text = stringResource(R.string.cta_menu),
            onClick = onMenu,
            leadingIcon = R.drawable.icon_home,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun ToolCard(
    tool: ToolRow,
    onSelect: () -> Unit,
    onUnlock: () -> Unit
) {
    val lockedDescription = stringResource(R.string.state_locked)
    val shape = RoundedCornerShape(18.dp)
    val borderColor = when {
        tool.active -> Amethyst
        tool.unlocked -> BorderSoft
        else -> SurfaceMuted
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 100.dp)
            .clip(shape)
            .background(SurfaceGlass.copy(alpha = if (tool.unlocked) 0.88f else 0.60f))
            .border(1.dp, borderColor, shape)
            .alpha(if (tool.unlocked) 1f else 0.72f)
            .semantics { if (!tool.unlocked) stateDescription = lockedDescription }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_3),
            contentDescription = stringResource(R.string.cd_wheel),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(46.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(tool.nameRes),
                style = MaterialTheme.typography.labelLarge,
                color = if (tool.unlocked) TextPrimary else TextMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.fmt_tool_stats,
                    tool.cuts,
                    tool.stressPerCut,
                    tool.inspects
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            if (!tool.unlocked) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.fmt_dust, formatGrouped(tool.price)),
                    style = MaterialTheme.typography.labelSmall,
                    color = AppraisalGold
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        when {
            tool.active -> Box(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Amethyst)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.chip_active),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
            }

            tool.unlocked -> TextButton(
                onClick = onSelect,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = stringResource(R.string.cta_select),
                    style = MaterialTheme.typography.labelLarge,
                    color = Lilac
                )
            }

            tool.affordable -> TextButton(
                onClick = onUnlock,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = stringResource(R.string.cta_unlock),
                    style = MaterialTheme.typography.labelLarge,
                    color = AppraisalGold
                )
            }

            else -> Text(
                text = stringResource(R.string.state_locked),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}
