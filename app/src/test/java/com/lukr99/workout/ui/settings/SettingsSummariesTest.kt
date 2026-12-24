package com.lukr99.workout.ui.settings

import com.lukr99.workout.settings.AccentColor
import com.lukr99.workout.settings.ThemeMode
import com.lukr99.workout.settings.UnitSystem
import com.lukr99.workout.ui.i18n.Language.Czech
import com.lukr99.workout.ui.i18n.Language.English
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsSummariesTest {
    @Test
    fun theSharedCategoriesSayWhatTheyAreSetTo() {
        assertEquals("Theme Dark, colour Blue", SettingsSummaries.appearance(ThemeMode.Dark, AccentColor.Blue, English))
        assertEquals("Pounds, rest 1:30", SettingsSummaries.workouts(UnitSystem.Imperial, 90, English))
        assertEquals("1 place", SettingsSummaries.locations(1, English))
        assertEquals("3 místa", SettingsSummaries.locations(3, Czech))
    }

    @Test
    fun healthConnectSaysWhetherItIsConnected() {
        assertEquals("Checking…", SettingsSummaries.healthConnect(available = false, connected = null, English))
        assertEquals("Not ready on this phone", SettingsSummaries.healthConnect(available = false, connected = false, English))
        assertEquals("Connected", SettingsSummaries.healthConnect(available = true, connected = true, English))
        assertEquals("Not connected", SettingsSummaries.healthConnect(available = true, connected = false, English))
    }

    @Test
    fun claudeAndBackup() {
        assertEquals("Connected", SettingsSummaries.claude(true, English))
        assertEquals("Not connected", SettingsSummaries.claude(false, English))
        assertEquals("Automatic backup off", SettingsSummaries.backup(null, English))
        assertEquals("Backs up daily", SettingsSummaries.backup(24, English))
        assertEquals("Backs up weekly", SettingsSummaries.backup(168, English))
    }

    @Test
    fun aWaitingVersionComesBeforeTheInstalledOne() {
        assertEquals("Version 2.12.0", SettingsSummaries.updates("2.12.0", null, English))
        assertEquals("Version 2.13.0 is ready", SettingsSummaries.updates("2.12.0", "2.13.0", English))
    }
}
