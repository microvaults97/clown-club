package com.ladmoqo4.tagvun.presentation.collection

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ladmoqo4.tagvun.R
import com.ladmoqo4.tagvun.core.di.AppViewModelFactory
import com.ladmoqo4.tagvun.core.theme.AppraisalGold
import com.ladmoqo4.tagvun.core.theme.SurfaceMuted
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.ui.GemSlot
import com.ladmoqo4.tagvun.core.ui.ScreenScaffold
import com.ladmoqo4.tagvun.core.ui.SecondaryButton
import com.ladmoqo4.tagvun.core.util.formatGrouped

@Composable
fun CollectionRoute(onMenu: () -> Unit) {
    val collectionViewModel: CollectionViewModel = viewModel(factory = AppViewModelFactory.factory)
    val state by collectionViewModel.state.collectAsStateWithLifecycle()
    CollectionScreen(state = state, onMenu = onMenu)
}

@Composable
fun CollectionScreen(
    state: CollectionUiState,
    onMenu: () -> Unit
) {
    val progress = if (state.total == 0) 0f else state.owned.toFloat() / state.total.toFloat()
    val fill by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "vault"
    )
    ScreenScaffold(
        title = stringResource(R.string.collection_title),
        badgeIcon = R.drawable.sprite_5,
        badgeDescription = stringResource(R.string.cd_loupe),
        trailing = {
            Text(
                text = stringResource(R.string.fmt_counter, state.owned, state.total),
                style = MaterialTheme.typography.labelLarge,
                color = AppraisalGold
            )
        }
    ) {
        Text(
            text = stringResource(R.string.fmt_gems_cut, state.owned, state.total),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(SurfaceMuted)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fill)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(AppraisalGold.copy(alpha = 0.60f), AppraisalGold)
                        )
                    )
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val pairs = state.rows.chunked(2)
            for (pair in pairs) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (gem in pair) {
                        GemSlot(
                            nameRes = gem.nameRes,
                            owned = gem.owned,
                            bestScore = stringResource(
                                R.string.fmt_best,
                                formatGrouped(gem.best)
                            ),
                            facets = gem.facets,
                            tint = Color(gem.tint),
                            modifier = Modifier
                                .weight(1f)
                                .height(146.dp)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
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
