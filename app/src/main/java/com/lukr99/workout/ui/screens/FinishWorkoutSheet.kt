package com.lukr99.workout.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukr99.workout.domain.Estimates
import com.lukr99.workout.domain.TemplateChange
import com.lukr99.workout.domain.WorkoutNameSuggestions
import com.lukr99.workout.domain.WorkoutSession
import com.lukr99.workout.domain.WorkoutTemplate
import com.lukr99.workout.domain.WorkoutTimeCap
import com.lukr99.workout.domain.changesIn
import com.lukr99.workout.domain.setIdsMarkedDone
import com.lukr99.workout.domain.untickedSetCount
import com.lukr99.workout.domain.withUntickedSets
import com.lukr99.workout.settings.UnitSystem
import com.lukr99.workout.ui.TemplateChoice
import com.lukr99.workout.ui.components.Format
import com.lukr99.workout.ui.theme.EmberTheme
import com.lukr99.workout.ui.theme.Numbers
import com.lukr99.workout.ui.i18n.LiveSheetsText
import com.lukr99.workout.ui.i18n.LocalLanguage
import com.lukr99.workout.ui.i18n.label
import com.lukr99.workout.domain.DEFAULT_WORKOUT_NAME
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * "Finish workout?" with the numbers so far. When the workout started from [template] and went
 * differently, it lists the changes and asks whether to update the template, keep it, or save the
 * changes as a new one. A workout past [WorkoutTimeCap] was forgotten, so it also asks when it ended.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun FinishWorkoutSheet(
    session: WorkoutSession,
    template: WorkoutTemplate?,
    units: UnitSystem,
    nowUtcMillis: Long,
    /**
     * The template choice, the new template's name, whether unticked sets count as done, and the
     * name picked for a workout that still had the default one (null keeps the name as it is), and
     * the finish picked for a forgotten workout (null means now).
     */
    onFinish: (TemplateChoice, String, Boolean, String?, Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = EmberTheme.colors
    val newNameLabel = LiveSheetsText.newTemplateName.text()
    val unticked = session.untickedSetCount
    // Someone who never ticks would lose the whole workout, so then counting is the default.
    var countUnticked by remember { mutableStateOf(session.setIdsMarkedDone.isEmpty()) }
    val finished = remember(session, countUnticked) { session.withUntickedSets(countUnticked, nowUtcMillis) }
    val changes = remember(finished, template) { template?.changesIn(finished).orEmpty() }
    var choice by remember { mutableStateOf(TemplateChoice.Update) }
    val copyWord = LiveSheetsText.copySuffix.text()
    var newName by remember(template) { mutableStateOf(template?.let { "${it.name} $copyWord" }.orEmpty()) }
    val sets = finished.entries.sumOf { e -> e.strengthSets.count { it.performedAtUtc != null } }
    val prs = finished.entries.sumOf { e -> e.strengthSets.count { it.isPr } }
    val volumeKg = finished.entries.sumOf { Estimates.volume(it.strengthSets) }
    val canName = WorkoutNameSuggestions.isDefaultName(session.name)
    val language = LocalLanguage.current
    val ideas = remember(finished, language) {
        if (!canName) emptyList() else {
            val start = Instant.fromEpochMilliseconds(session.startedAtUtc).toLocalDateTime(TimeZone.currentSystemDefault())
            WorkoutNameSuggestions.build(finished, start.hour, start.dayOfWeek.ordinal + 1).map { it.label(language) }
        }
    }
    var workoutName by remember { mutableStateOf("") }
    val forgotten = WorkoutTimeCap.isOver(session, nowUtcMillis)
    var pickedFinish by rememberSaveable(session.id) { mutableStateOf(WorkoutTimeCap.suggestedFinish(session)) }
    val finishAt = if (forgotten) pickedFinish else nowUtcMillis
    val workoutNameLabel = LiveSheetsText.nameFieldLabel.text()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 20.dp)) {
            Text((if (forgotten) LiveSheetsText.forgottenTitle else LiveSheetsText.finishTitle).text(), style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
            Text(session.name, style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
            if (forgotten) FinishTimePicker(session, pickedFinish, onPick = { pickedFinish = it })
            Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Stat(Format.duration(WorkoutTimeCap.elapsedMillis(session.startedAtUtc, finishAt) / 1000), "", LiveSheetsText.statTime.text(), Modifier.weight(1f))
                Stat(Format.volume(volumeKg, units), Format.unitLabel(units), LiveSheetsText.statLifted.text(), Modifier.weight(1f))
                Stat(sets.toString(), "", LiveSheetsText.statSets.text(), Modifier.weight(1f))
                Stat(prs.toString(), "", LiveSheetsText.statPrs.text(), Modifier.weight(1f), highlight = prs > 0)
            }
            if (canName) {
                Text(
                    LiveSheetsText.nameTitle.text(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ideas.forEach { idea ->
                        NameChip(idea, selected = workoutName.trim() == idea) { workoutName = if (workoutName.trim() == idea) "" else idea }
                    }
                }
                val nameShape = RoundedCornerShape(14.dp)
                BasicTextField(
                    value = workoutName,
                    onValueChange = { workoutName = it.take(60) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.primary),
                    decorationBox = { inner ->
                        if (workoutName.isEmpty()) Text(LiveSheetsText.namePlaceholder.text(), style = MaterialTheme.typography.bodyLarge, color = colors.textTertiary)
                        inner()
                    },
                    modifier = Modifier.padding(top = 10.dp).fillMaxWidth().clip(nameShape).background(colors.surfaceRaised)
                        .border(1.dp, colors.border, nameShape).padding(14.dp).semantics { contentDescription = workoutNameLabel },
                )
                Text(
                    LiveSheetsText.nameHint.text("name" to DEFAULT_WORKOUT_NAME),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            if (unticked > 0) {
                Text(
                    LiveSheetsText.notTicked.text(unticked),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
                )
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Choice(LiveSheetsText.leaveOut.text(), LiveSheetsText.leaveOutHint.text(), !countUnticked) { countUnticked = false }
                    Choice(LiveSheetsText.countAsDone.text(), LiveSheetsText.countAsDoneHint.text(), countUnticked) { countUnticked = true }
                }
            }
            if (template != null && changes.isNotEmpty()) {
                Text(
                    LiveSheetsText.youChanged.text("name" to template.name.uppercase()),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
                )
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.surfaceRaised).padding(horizontal = 12.dp, vertical = 6.dp)) {
                    changes.forEach { ChangeLine(it) }
                }
                Column(Modifier.padding(top = 12.dp).selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Choice(LiveSheetsText.updateTemplate.text("name" to template.name), LiveSheetsText.updateTemplateHint.text(), choice == TemplateChoice.Update) { choice = TemplateChoice.Update }
                    Choice(LiveSheetsText.keepTemplate.text("name" to template.name), LiveSheetsText.keepTemplateHint.text(), choice == TemplateChoice.Keep) { choice = TemplateChoice.Keep }
                    Choice(LiveSheetsText.saveAsNew.text(), LiveSheetsText.saveAsNewHint.text("name" to template.name), choice == TemplateChoice.SaveAsNew) { choice = TemplateChoice.SaveAsNew }
                }
                if (choice == TemplateChoice.SaveAsNew) {
                    val shape = RoundedCornerShape(14.dp)
                    BasicTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                        cursorBrush = SolidColor(colors.primary),
                        modifier = Modifier.padding(top = 10.dp).fillMaxWidth().clip(shape).background(colors.surfaceRaised)
                            .border(1.dp, colors.border, shape).padding(14.dp).semantics { contentDescription = newNameLabel },
                    )
                }
            }
            Row(Modifier.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Pill((if (forgotten) LiveSheetsText.notNow else LiveSheetsText.keepGoing).text(), filled = false, Modifier.weight(1f), onDismiss)
                Pill(LiveSheetsText.finish.text(), filled = true, Modifier.weight(1f)) {
                    onFinish(
                        if (template != null && changes.isNotEmpty()) choice else TemplateChoice.Keep,
                        newName,
                        countUnticked,
                        workoutName.trim().takeIf { canName && it.isNotEmpty() },
                        pickedFinish.takeIf { forgotten },
                    )
                }
            }
        }
    }
}

@Composable
private fun Stat(value: String, unit: String, label: String, modifier: Modifier, highlight: Boolean = false) {
    val colors = EmberTheme.colors
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(colors.surfaceRaised).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = Numbers.copy(fontSize = 20.sp), color = if (highlight) colors.success else colors.textPrimary, maxLines = 1)
            if (unit.isNotBlank()) Text(" $unit", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary, modifier = Modifier.padding(bottom = 2.dp))
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
    }
}

@Composable
private fun ChangeLine(change: TemplateChange) {
    val colors = EmberTheme.colors
    val (icon, tint, text) = when (change) {
        is TemplateChange.Added -> Triple(Icons.Rounded.Add, colors.success, LiveSheetsText.changeAdded.text("name" to change.exerciseName))
        is TemplateChange.Skipped -> Triple(Icons.Rounded.Remove, colors.textTertiary, LiveSheetsText.changeSkipped.text("name" to change.exerciseName))
        is TemplateChange.SetCount -> Triple(
            Icons.Rounded.SwapVert,
            colors.primaryText,
            LiveSheetsText.changeSetCount.text(change.done, "name" to change.exerciseName, "planned" to change.planned),
        )
    }
    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
    }
}

@Composable
internal fun NameChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = EmberTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Box(
        Modifier.clip(shape)
            .background(if (selected) colors.primarySoft else colors.surface)
            .border(1.5.dp, if (selected) colors.primary else colors.border, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
    }
}

@Composable
private fun Choice(title: String, hint: String, selected: Boolean, onClick: () -> Unit) {
    val colors = EmberTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (selected) colors.primarySoft else colors.surface)
            .border(1.5.dp, if (selected) colors.primary else colors.border, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(22.dp).clip(CircleShape)
                .then(if (selected) Modifier.border(7.dp, colors.primary, CircleShape) else Modifier.border(2.dp, colors.border, CircleShape)),
        )
        Column {
            Text(title, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(hint, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
        }
    }
}

@Composable
private fun Pill(text: String, filled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = EmberTheme.colors
    val shape = RoundedCornerShape(27.dp)
    Box(
        modifier.height(54.dp).clip(shape)
            .background(if (filled) colors.primary else colors.surfaceRaised)
            .then(if (filled) Modifier else Modifier.border(1.dp, colors.border, shape))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontWeight = FontWeight.Bold, color = if (filled) colors.onPrimary else colors.textPrimary)
    }
}
