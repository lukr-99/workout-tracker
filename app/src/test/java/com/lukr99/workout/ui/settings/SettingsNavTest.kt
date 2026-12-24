package com.lukr99.workout.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsNavTest {
    private val android = SettingsNav.categories { true }
    private val web = SettingsNav.categories { false }

    @Test
    fun eachPlatformListsOnlyWhatItHasInTheGuidesOrder() {
        assertEquals(listOf("appearance", "workouts", "locations", "health", "claude", "data", "updates", "about"), android.map { it.id })
        assertEquals(listOf("appearance", "workouts", "locations", "data", "about"), web.map { it.id })
    }

    @Test
    fun aPhoneShowsTheListUntilACategoryIsOpen() {
        assertNull(SettingsNav.shownPage(null, wide = false, android))
        assertEquals(SettingsCategory.Updates, SettingsNav.shownPage("updates", wide = false, android))
    }

    @Test
    fun aWideWindowAlwaysShowsAPage() {
        assertEquals(SettingsCategory.Appearance, SettingsNav.shownPage(null, wide = true, android))
        assertEquals(SettingsCategory.Claude, SettingsNav.shownPage("claude", wide = true, android))
    }

    @Test
    fun anUnknownOrMissingCategoryFallsBackToTheList() {
        assertNull(SettingsNav.shownPage("gone", wide = false, android))
        assertNull(SettingsNav.shownPage("updates", wide = false, web))
        assertNull("About is its own screen", SettingsNav.shownPage("about", wide = false, android))
        assertEquals(SettingsCategory.Appearance, SettingsNav.shownPage("updates", wide = true, web))
    }

    @Test
    fun backClosesAPageOnlyWhereItCoversTheList() {
        assertTrue(SettingsNav.backCloses(SettingsCategory.Claude, wide = false))
        assertFalse(SettingsNav.backCloses(SettingsCategory.Claude, wide = true))
        assertFalse(SettingsNav.backCloses(null, wide = false))
    }

    @Test
    fun sideBySideStartsAt720() {
        assertFalse(SettingsNav.isWide(719f))
        assertTrue(SettingsNav.isWide(720f))
    }
}
