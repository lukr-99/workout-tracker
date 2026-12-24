package com.lukr99.workout.ui.settings

import com.lukr99.workout.settings.AccentColor
import com.lukr99.workout.settings.ThemeMode
import com.lukr99.workout.settings.UnitSystem
import com.lukr99.workout.ui.components.Format
import com.lukr99.workout.ui.i18n.Language
import com.lukr99.workout.ui.i18n.Msg
import com.lukr99.workout.ui.i18n.SettingsText

/**
 * The line under each category in the Settings list: what it is set to now, so the page often does
 * not need opening. Plain functions, values in and text out.
 */
object SettingsSummaries {
    fun appearance(theme: ThemeMode, accent: AccentColor, language: Language): String =
        SettingsText.summaryAppearance.get(language, "theme" to themeLabel(theme).get(language), "accent" to accentLabel(accent).get(language))

    fun workouts(units: UnitSystem, restSeconds: Int, language: Language): String =
        SettingsText.summaryWorkouts.get(language, "unit" to unitLabel(units).get(language), "rest" to Format.clock(restSeconds))

    fun locations(places: Int, language: Language): String = SettingsText.summaryLocations.get(language, places)

    /** [connected] is null while that is still being checked. */
    fun healthConnect(available: Boolean, connected: Boolean?, language: Language): String = when {
        connected == null -> SettingsText.summaryChecking
        !available -> SettingsText.summaryUnavailable
        connected -> SettingsText.summaryConnected
        else -> SettingsText.summaryNotConnected
    }.get(language)

    fun claude(connected: Boolean, language: Language): String =
        (if (connected) SettingsText.summaryConnected else SettingsText.summaryNotConnected).get(language)

    /** [backupEveryHours] is null when automatic backup is off. */
    fun backup(backupEveryHours: Long?, language: Language): String = when {
        backupEveryHours == null -> SettingsText.summaryBackupOff
        backupEveryHours <= 24 -> SettingsText.summaryBackupDaily
        else -> SettingsText.summaryBackupWeekly
    }.get(language)

    /** A waiting version comes before the installed one. */
    fun updates(version: String, waiting: String?, language: Language): String =
        if (waiting != null) SettingsText.summaryUpdateReady.get(language, "version" to waiting) else version(version, language)

    fun version(version: String, language: Language): String = SettingsText.summaryVersion.get(language, "version" to version)

    fun themeLabel(theme: ThemeMode): Msg = when (theme) {
        ThemeMode.System -> SettingsText.themeSystem
        ThemeMode.Light -> SettingsText.themeLight
        ThemeMode.Dark -> SettingsText.themeDark
    }

    fun accentLabel(accent: AccentColor): Msg = when (accent) {
        AccentColor.Ember -> SettingsText.accentEmber
        AccentColor.Blue -> SettingsText.accentBlue
        AccentColor.Green -> SettingsText.accentGreen
        AccentColor.Rose -> SettingsText.accentRose
        AccentColor.Purple -> SettingsText.accentPurple
    }

    fun unitLabel(units: UnitSystem): Msg = if (units == UnitSystem.Metric) SettingsText.kilograms else SettingsText.pounds
}
