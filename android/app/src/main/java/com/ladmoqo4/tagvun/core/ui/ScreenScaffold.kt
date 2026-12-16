package com.ladmoqo4.tagvun.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.ladmoqo4.tagvun.core.theme.Amethyst
import com.ladmoqo4.tagvun.core.theme.BgDeep
import com.ladmoqo4.tagvun.core.theme.BgMid
import com.ladmoqo4.tagvun.core.theme.BgVeil
import com.ladmoqo4.tagvun.core.theme.TextPrimary

@Composable
fun ScreenScaffold(
    title: String,
    badgeIcon: Int,
    badgeDescription: String,
    trailing: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    AppBackdrop(
        overlay = listOf(
            BgVeil.copy(alpha = 0.88f),
            BgMid.copy(alpha = 0.78f),
            BgDeep.copy(alpha = 0.94f)
        ),
        bloom = Amethyst.copy(alpha = 0.16f),
        bloomRadius = 520f,
        facetPattern = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(badgeIcon),
                    contentDescription = badgeDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailing
                )
            }
            content()
        }
    }
}
