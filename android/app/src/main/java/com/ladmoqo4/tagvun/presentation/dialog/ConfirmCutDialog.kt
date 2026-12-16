package com.ladmoqo4.tagvun.presentation.dialog

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ladmoqo4.tagvun.R
import com.ladmoqo4.tagvun.core.theme.FlawCrimson
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.ui.DialogShell
import com.ladmoqo4.tagvun.core.ui.PrimaryButton
import com.ladmoqo4.tagvun.core.ui.SecondaryButton

@Composable
fun ConfirmCutDialog(
    projectedStress: Int,
    preview: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    DialogShell(
        title = stringResource(R.string.risky_title),
        onDismiss = onCancel
    ) {
        Text(
            text = stringResource(R.string.fmt_stress_reach, projectedStress),
            style = MaterialTheme.typography.bodyLarge,
            color = FlawCrimson
        )
        Text(
            text = preview,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        PrimaryButton(
            text = stringResource(R.string.cta_cut_anyway),
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth(),
            startColor = FlawCrimson,
            endColor = FlawCrimson.copy(alpha = 0.75f)
        )
        SecondaryButton(
            text = stringResource(R.string.cta_cancel),
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
