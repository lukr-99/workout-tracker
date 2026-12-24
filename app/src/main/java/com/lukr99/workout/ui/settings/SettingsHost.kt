package com.lukr99.workout.ui.settings

import androidx.compose.runtime.Composable
import com.lukr99.workout.ui.about.AboutEdition

/**
 * What Settings asks of the platform: its extra rows and their state, its dialogs and the version text. Android
 * implements it with Health Connect, backup and the updater; the web edition has no extra rows.
 */
interface SettingsHost {
    /** The version shown in the footer. */
    val appVersion: String

    /** Which build this is, for the About page. */
    val edition: AboutEdition

    /** Whether this platform has rows for [slot]. */
    fun has(slot: SettingsSlot): Boolean

    /** The platform's rows for [slot]. Only called when [has] is true. */
    @Composable
    fun Rows(slot: SettingsSlot, onOpenPrivacy: () -> Unit)

    /** [category]'s current state for the list, or null when the shared settings say it. */
    @Composable
    fun summary(category: SettingsCategory): String?

    /** Whether [category] waits for the person, such as Updates with a new version. Its summary says why. */
    @Composable
    fun needsAttention(category: SettingsCategory): Boolean

    /** What is wrong right now, shown above the list. */
    @Composable
    fun problems(): List<SettingsProblem>

    /** Dialogs and one-time effects that belong to the whole screen, such as the update offer. */
    @Composable
    fun Overlays()
}
