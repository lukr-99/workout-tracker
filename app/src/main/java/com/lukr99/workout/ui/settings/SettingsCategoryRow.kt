package com.lukr99.workout.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lukr99.workout.ui.theme.EmberTheme

/**
 * One category in the Settings list: its icon, name, current state and an arrow. The whole row is the
 * button. [selected] is null on a phone, where no row is ever selected, so a screen reader does not
 * say "not selected" on each one. [attention] puts a dot on the icon; the summary says why.
 */
@Composable
internal fun SettingsCategoryRow(
    category: SettingsCategory,
    summary: String,
    attention: Boolean,
    selected: Boolean?,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
) {
    val colors = EmberTheme.colors
    val shape = RoundedCornerShape(18.dp)
    val tap = if (selected == null) {
        Modifier.clickable(role = Role.Button, onClick = onOpen)
    } else {
        Modifier.selectable(selected = selected, role = Role.Button, onClick = onOpen)
    }
    Row(
        modifier.fillMaxWidth().clip(shape)
            .background(if (selected == true) colors.primarySoft else colors.surface)
            .border(1.dp, if (selected == true) colors.primary else colors.border, shape)
            .then(tap)
            .heightIn(min = 64.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box {
            Box(Modifier.size(40.dp).clip(CircleShape).background(colors.primarySoft), contentAlignment = Alignment.Center) {
                Icon(category.icon, contentDescription = null, tint = colors.primaryText, modifier = Modifier.size(22.dp))
            }
            if (attention) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(12.dp).clip(CircleShape).background(colors.primary)
                        .border(2.dp, colors.surface, CircleShape),
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(category.title.text(), style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Text(
                summary,
                style = MaterialTheme.typography.bodyMedium,
                color = if (attention) colors.primaryText else colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(22.dp),
        )
    }
}
