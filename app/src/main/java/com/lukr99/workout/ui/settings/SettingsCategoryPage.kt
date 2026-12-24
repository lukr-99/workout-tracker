package com.lukr99.workout.ui.settings

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import com.lukr99.workout.ui.i18n.SettingsText
import com.lukr99.workout.ui.theme.EmberTheme

/**
 * One category's page: its title, what it is for, and a card with only its settings. [onBack] is null
 * in a wide window, where the list is on screen anyway. Call it inside `key(category)`, so each page
 * opens at its own top.
 */
@Composable
internal fun SettingsCategoryPage(
    category: SettingsCategory,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    rows: @Composable ColumnScope.() -> Unit,
) {
    val colors = EmberTheme.colors
    val title = remember { FocusRequester() }
    // Only where the page replaced the list: beside it, focus belongs on the row that was pressed.
    LaunchedEffect(Unit) { if (onBack != null) runCatching { title.requestFocus() } }
    Column(modifier.fillMaxHeight().testTag(AppTags.settingsPage(category.id))) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (onBack != null) {
                RoundIconButton(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    SettingsText.backToSettings.text(),
                    onBack,
                    Modifier.testTag(AppTags.SETTINGS_BACK),
                )
            }
            Text(
                category.title.text(),
                style = MaterialTheme.typography.displayLarge,
                color = colors.textPrimary,
                modifier = Modifier.focusRequester(title).focusable().semantics { heading() },
            )
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 6.dp, bottom = 40.dp)) {
            Text(
                category.description.text(),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            SettingsCard(content = rows)
        }
    }
}
