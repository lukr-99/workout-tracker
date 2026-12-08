package com.lukr99.workout.ui.i18n

import com.lukr99.workout.domain.WorkoutNameSuggestions.Group
import com.lukr99.workout.domain.WorkoutNameSuggestions.NameIdea
import com.lukr99.workout.domain.WorkoutNameSuggestions.TimeOfDay

/** The words for a [NameIdea] in [language]. Pure, so tests can check each language. */
fun NameIdea.label(language: Language): String = when (this) {
    is NameIdea.GroupDay -> group.dayText(language)
    is NameIdea.TwoGroups -> LiveSheetsText.twoGroups
        .get(language, "first" to first.wordText(language), "second" to second.wordText(language))
        .replaceFirstChar { it.uppercase() }
    is NameIdea.TimeGroup -> LiveSheetsText.timeGroup
        .get(language, "time" to time.text(language), "group" to group.wordText(language))
        .replaceFirstChar { it.uppercase() }
    is NameIdea.DayGroup -> LiveSheetsText.dayGroup
        .get(language, "day" to weekdayText(isoWeekday, language), "group" to group.wordText(language))
        .replaceFirstChar { it.uppercase() }
    is NameIdea.Exercise -> LiveSheetsText.exerciseName.get(language, "name" to name)
    is NameIdea.TimeWorkout -> LiveSheetsText.timeWorkout.get(language, "time" to time.text(language)).replaceFirstChar { it.uppercase() }
    is NameIdea.DayWorkout -> LiveSheetsText.dayWorkout.get(language, "day" to weekdayText(isoWeekday, language))
}

private fun Group.wordText(language: Language): String = when (this) {
    Group.Push -> LiveSheetsText.groupPush
    Group.Pull -> LiveSheetsText.groupPull
    Group.Legs -> LiveSheetsText.groupLegs
    Group.Core -> LiveSheetsText.groupCore
    Group.Arms -> LiveSheetsText.groupArms
    Group.FullBody -> LiveSheetsText.groupFullBody
    Group.Cardio -> LiveSheetsText.groupCardio
}.get(language)

private fun Group.dayText(language: Language): String = when (this) {
    Group.Push -> LiveSheetsText.dayPush
    Group.Pull -> LiveSheetsText.dayPull
    Group.Legs -> LiveSheetsText.dayLegs
    Group.Core -> LiveSheetsText.dayCore
    Group.Arms -> LiveSheetsText.dayArms
    Group.FullBody -> LiveSheetsText.dayFullBody
    Group.Cardio -> LiveSheetsText.dayCardio
}.get(language)

private fun TimeOfDay.text(language: Language): String = when (this) {
    TimeOfDay.Morning -> LiveSheetsText.timeMorning
    TimeOfDay.Afternoon -> LiveSheetsText.timeAfternoon
    TimeOfDay.Evening -> LiveSheetsText.timeEvening
    TimeOfDay.Night -> LiveSheetsText.timeNight
}.get(language)

private fun weekdayText(isoWeekday: Int, language: Language): String = when (isoWeekday) {
    1 -> LiveSheetsText.weekdayMonday
    2 -> LiveSheetsText.weekdayTuesday
    3 -> LiveSheetsText.weekdayWednesday
    4 -> LiveSheetsText.weekdayThursday
    5 -> LiveSheetsText.weekdayFriday
    6 -> LiveSheetsText.weekdaySaturday
    else -> LiveSheetsText.weekdaySunday
}.get(language)
