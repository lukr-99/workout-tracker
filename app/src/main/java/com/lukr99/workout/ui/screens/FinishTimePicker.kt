package com.lukr99.workout.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukr99.workout.domain.WorkoutSession
import com.lukr99.workout.domain.WorkoutTimeCap
import com.lukr99.workout.ui.components.Format
import com.lukr99.workout.ui.i18n.CommonText
import com.lukr99.workout.ui.i18n.LiveSheetsText
import com.lukr99.workout.ui.theme.EmberTheme
import com.lukr99.workout.ui.theme.Numbers
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * "When did you finish?" for a workout that ran past [WorkoutTimeCap]: the picked day and time, a few
 * likely ones to tap, and a clock for any other. It only asks for a time of day, because the finish is
 * always within a day of the start.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FinishTimePicker(session: WorkoutSession, finish: Long, onPick: (Long) -> Unit) {
    val colors = EmberTheme.colors
    val shape = RoundedCornerShape(14.dp)
    var clockOpen by rememberSaveable { mutableStateOf(false) }
    Column {
        Text(
            LiveSheetsText.forgottenHint.text("start" to dayAndTime(session.startedAtUtc)),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            LiveSheetsText.finishTime.text(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            color = colors.textSecondary,
            modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
        )
        Row(
            Modifier.fillMaxWidth().clip(shape).background(colors.surfaceRaised).border(1.dp, colors.border, shape)
                .clickable(role = Role.Button) { clockOpen = true }
                .padding(14.dp)
                .testTag(LiveWorkoutTags.FINISH_TIME),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(dayAndTime(finish), style = Numbers.copy(fontSize = 22.sp), color = colors.textPrimary, modifier = Modifier.weight(1f))
            Text(LiveSheetsText.changeFinishTime.text(), fontWeight = FontWeight.SemiBold, color = colors.primaryText)
        }
        FlowRow(
            Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val lastSet = WorkoutTimeCap.lastActivity(session)
            lastSet?.let { last ->
                NameChip(LiveSheetsText.finishAfterLastSet.text("time" to Format.clockTime(last)), selected = finish == last) { onPick(last) }
            }
            listOf(
                60 to LiveSheetsText.finishAfterHour,
                90 to LiveSheetsText.finishAfterHourAndHalf,
                120 to LiveSheetsText.finishAfterTwoHours,
            ).forEach { (minutes, label) ->
                val at = session.startedAtUtc + minutes * 60_000L
                // A last set right on the hour already has its chip.
                if (at != lastSet) NameChip(label.text(), selected = finish == at) { onPick(at) }
            }
        }
    }
    if (clockOpen) {
        FinishClockDialog(
            initial = finish,
            onPick = { hour, minute ->
                clockOpen = false
                onPick(WorkoutTimeCap.finishAt(session.startedAtUtc, hour, minute, TimeZone.currentSystemDefault()))
            },
            onDismiss = { clockOpen = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinishClockDialog(initial: Long, onPick: (Int, Int) -> Unit, onDismiss: () -> Unit) {
    val start = Instant.fromEpochMilliseconds(initial).toLocalDateTime(TimeZone.currentSystemDefault())
    val clock = rememberTimePickerState(initialHour = start.hour, initialMinute = start.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(LiveSheetsText.forgottenTitle.text()) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) { TimePicker(clock) } },
        confirmButton = { TextButton(onClick = { onPick(clock.hour, clock.minute) }) { Text(LiveSheetsText.useFinishTime.text()) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(CommonText.cancel.text(), color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
    )
}

private fun dayAndTime(millis: Long): String = "${Format.date(millis)}, ${Format.clockTime(millis)}"
