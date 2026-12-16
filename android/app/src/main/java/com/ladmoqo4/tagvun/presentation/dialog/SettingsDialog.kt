package com.ladmoqo4.tagvun.presentation.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.ladmoqo4.tagvun.R
import com.ladmoqo4.tagvun.core.theme.Amethyst
import com.ladmoqo4.tagvun.core.theme.BorderSoft
import com.ladmoqo4.tagvun.core.theme.Lilac
import com.ladmoqo4.tagvun.core.theme.SurfaceMuted
import com.ladmoqo4.tagvun.core.theme.TextMuted
import com.ladmoqo4.tagvun.core.theme.TextPrimary
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.ui.DialogShell
import com.ladmoqo4.tagvun.core.ui.SecondaryButton
import com.ladmoqo4.tagvun.domain.model.GameSettings

@Composable
fun SettingsDialog(
    settings: GameSettings,
    onAssistMarkers: (Boolean) -> Unit,
    onPlaneGuides: (Boolean) -> Unit,
    onCutConfirm: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    DialogShell(
        title = stringResource(R.string.settings_title),
        onDismiss = onDismiss
    ) {
        SettingRow(
            label = stringResource(R.string.setting_assist),
            note = stringResource(R.string.setting_assist_note),
            checked = settings.assistMarkers,
            onCheckedChange = onAssistMarkers
        )
        SettingRow(
            label = stringResource(R.string.setting_guides),
            note = stringResource(R.string.setting_guides_note),
            checked = settings.planeGuides,
            onCheckedChange = onPlaneGuides
        )
        SettingRow(
            label = stringResource(R.string.setting_confirm),
            note = stringResource(R.string.setting_confirm_note),
            checked = settings.cutConfirm,
            onCheckedChange = onCutConfirm
        )
        Spacer(modifier = Modifier.height(4.dp))
        SecondaryButton(
            text = stringResource(R.string.cta_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SettingRow(
    label: String,
    note: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val description = if (checked) label else note
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceMuted.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { stateDescription = description },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            Text(
                text = note,
                style = MaterialTheme.typography.labelSmall,
                color = if (checked) TextSecondary else TextMuted
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = Amethyst,
                checkedBorderColor = Lilac,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = SurfaceMuted,
                uncheckedBorderColor = BorderSoft
            )
        )
    }
}
