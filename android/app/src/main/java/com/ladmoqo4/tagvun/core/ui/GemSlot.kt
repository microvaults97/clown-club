package com.ladmoqo4.tagvun.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ladmoqo4.tagvun.R
import com.ladmoqo4.tagvun.core.theme.AppraisalGold
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.theme.SurfaceGlass
import com.ladmoqo4.tagvun.core.theme.SurfaceMuted
import com.ladmoqo4.tagvun.core.theme.TextMuted
import com.ladmoqo4.tagvun.core.theme.TextPrimary

@Composable
fun GemSlot(
    nameRes: Int,
    owned: Boolean,
    bestScore: String,
    facets: Int,
    tint: Color,
    modifier: Modifier = Modifier,
    spriteSize: Int = 64
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(SurfaceGlass.copy(alpha = if (owned) 0.90f else 0.62f))
            .border(1.dp, if (owned) tint.copy(alpha = 0.45f) else SurfaceMuted, shape)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (owned) {
            Image(
                painter = painterResource(R.drawable.sprite_2),
                contentDescription = stringResource(R.string.cd_gem),
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(tint, BlendMode.Modulate),
                modifier = Modifier.size(spriteSize.dp)
            )
        } else {
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.cd_rough),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(spriteSize.dp)
                    .alpha(0.25f)
            )
        }
        Text(
            text = stringResource(nameRes),
            style = MaterialTheme.typography.labelSmall,
            color = if (owned) TextPrimary else TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
        if (owned) {
            Text(
                text = bestScore,
                style = MaterialTheme.typography.labelSmall,
                color = AppraisalGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = stringResource(R.string.fmt_facets, facets),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(
                text = stringResource(R.string.empty_not_cut),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
