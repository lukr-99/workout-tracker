package com.lukr99.workout.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lukr99.workout.ui.i18n.SettingsText
import com.lukr99.workout.ui.theme.EmberTheme

/** What is wrong right now, above the category list, each with a button to the page that helps. */
@Composable
internal fun SettingsProblemCard(problems: List<SettingsProblem>, onOpen: (SettingsCategory) -> Unit) {
    val colors = EmberTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(colors.surface).border(1.5.dp, colors.danger, shape)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            SettingsText.problemsTitle.text(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.danger,
            modifier = Modifier.semantics { heading() },
        )
        problems.forEachIndexed { index, problem ->
            ButtonRow(
                label = problem.category.title.text(),
                hint = problem.message,
                action = SettingsText.openProblem.text(),
                first = index == 0,
                onClick = { onOpen(problem.category) },
            )
        }
    }
}
