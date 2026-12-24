package com.lukr99.workout.ui.settings

import androidx.compose.runtime.Composable
import com.lukr99.workout.ui.about.AboutEdition

/** A platform with every slot, for tests: [waiting] is a new version, [problem] something wrong. */
class FakeSettingsHost(private val waiting: Boolean = false, private val problem: Boolean = false) : SettingsHost {
    override val appVersion = "2.12.0"
    override val edition = AboutEdition.Android

    override fun has(slot: SettingsSlot): Boolean = true

    @Composable
    override fun Rows(slot: SettingsSlot, onOpenPrivacy: () -> Unit) = SettingsRow("Rows of $slot", null, first = slot != SettingsSlot.Catalog)

    @Composable
    override fun summary(category: SettingsCategory): String? = when (category) {
        SettingsCategory.HealthConnect -> "Connected"
        SettingsCategory.Claude -> "Not connected"
        SettingsCategory.YourData -> "Backs up daily"
        SettingsCategory.Updates -> if (waiting) "Version 2.13.0 is ready" else "Version 2.12.0"
        else -> null
    }

    @Composable
    override fun needsAttention(category: SettingsCategory): Boolean = waiting && category == SettingsCategory.Updates

    @Composable
    override fun problems(): List<SettingsProblem> =
        if (problem) listOf(SettingsProblem(SettingsCategory.YourData, "The last automatic backup failed.")) else emptyList()

    @Composable
    override fun Overlays() = Unit
}
