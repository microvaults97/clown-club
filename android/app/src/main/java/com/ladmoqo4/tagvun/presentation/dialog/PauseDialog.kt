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
import com.ladmoqo4.tagvun.core.theme.TextSecondary
import com.ladmoqo4.tagvun.core.ui.DialogShell
import com.ladmoqo4.tagvun.core.ui.PrimaryButton
import com.ladmoqo4.tagvun.core.ui.SecondaryButton

@Composable
fun PauseDialog(
    detail: String,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    DialogShell(
        title = stringResource(R.string.pause_title),
        onDismiss = onResume
    ) {
        Text(
            text = detail,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        PrimaryButton(
            text = stringResource(R.string.cta_resume),
            onClick = onResume,
            modifier = Modifier.fillMaxWidth()
        )
        SecondaryButton(
            text = stringResource(R.string.cta_menu),
            onClick = onMenu,
            leadingIcon = R.drawable.icon_home,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
