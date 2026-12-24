package com.lukr99.workout.ui.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lukr99.workout.ui.AppTags
import com.lukr99.workout.ui.components.RoundIconButton
import com.lukr99.workout.ui.i18n.CommonText
import com.lukr99.workout.ui.i18n.SettingsText
import com.lukr99.workout.ui.theme.EmberTheme

/**
 * What Settings opens on: the title, any problems, then one row per category. [scroll] is held by the
 * screen, so the list is where it was after Back. [focusOn] is the row that was just closed.
 */
@Composable
internal fun SettingsCategoryList(
    categories: List<SettingsCategory>,
    selected: SettingsCategory?,
    wide: Boolean,
    problems: List<SettingsProblem>,
    scroll: ScrollState,
    focusOn: SettingsCategory?,
    summary: @Composable (SettingsCategory) -> String,
    attention: @Composable (SettingsCategory) -> Boolean,
    onOpen: (SettingsCategory) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EmberTheme.colors
    val closedRow = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (focusOn != null) runCatching { closedRow.requestFocus() } }
    Column(modifier.fillMaxHeight().testTag(AppTags.SETTINGS_LIST)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RoundIconButton(Icons.AutoMirrored.Rounded.ArrowBack, CommonText.back.text(), onBack)
            Text(
                SettingsText.title.text(),
                style = MaterialTheme.typography.displayLarge,
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }
        Column(
            Modifier.weight(1f).verticalScroll(scroll).padding(top = 6.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                SettingsText.lead.text(),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            if (problems.isNotEmpty()) SettingsProblemCard(problems, onOpen)
            categories.forEach { category ->
                SettingsCategoryRow(
                    category = category,
                    summary = summary(category),
                    attention = attention(category),
                    selected = if (wide) category == selected else null,
                    modifier = Modifier.testTag(AppTags.settingsCategory(category.id))
                        .then(if (category == focusOn) Modifier.focusRequester(closedRow) else Modifier),
                    onOpen = { onOpen(category) },
                )
            }
        }
    }
}
