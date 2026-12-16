package com.ladmoqo4.tagvun.presentation.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ladmoqo4.tagvun.R
import com.ladmoqo4.tagvun.core.theme.FlawCrimson
import com.ladmoqo4.tagvun.core.theme.SurfaceMuted
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.ui.DialogShell
import com.ladmoqo4.tagvun.core.ui.SecondaryButton

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
    DialogShell(
        title = stringResource(R.string.rules_title),
        onDismiss = onDismiss
    ) {
        Text(
            text = stringResource(R.string.rules_step_1),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = stringResource(R.string.rules_step_2),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = stringResource(R.string.rules_step_3),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceMuted.copy(alpha = 0.70f))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = stringResource(R.string.cd_shards),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.rules_legend),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Text(
            text = stringResource(R.string.rules_warning),
            style = MaterialTheme.typography.labelSmall,
            color = FlawCrimson
        )
        Spacer(modifier = Modifier.height(4.dp))
        SecondaryButton(
            text = stringResource(R.string.cta_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
