package com.lukr99.workout.ui.settings

/**
 * How Settings moves between its category list and the categories' pages, from CodePrint's settings
 * guide, without UI types so the rules have unit tests. On a phone the list and a page take turns. In
 * a wide window the list stays on the left and a page is always open beside it.
 */
object SettingsNav {
    /** From this content width, in dp, the list and the open page sit side by side. */
    const val WIDE_MIN_WIDTH_DP = 720f

    fun isWide(contentWidthDp: Float): Boolean = contentWidthDp >= WIDE_MIN_WIDTH_DP

    /** The categories this platform has. The others are left out, not shown disabled. */
    fun categories(has: (SettingsSlot) -> Boolean): List<SettingsCategory> = SettingsCategory.entries.filter {
        when (it) {
            SettingsCategory.HealthConnect -> has(SettingsSlot.HealthConnect)
            SettingsCategory.Claude -> has(SettingsSlot.Claude)
            SettingsCategory.Updates -> has(SettingsSlot.Updates)
            else -> true
        }
    }

    /** About is a screen of its own, so its row opens that instead of a page here. */
    fun opensOwnScreen(category: SettingsCategory): Boolean = category == SettingsCategory.About

    /**
     * The page to show for the open category's id, or null for the list alone. An unknown id, or a
     * category this platform does not have, counts as none open; a wide window then shows the first.
     */
    fun shownPage(openId: String?, wide: Boolean, categories: List<SettingsCategory>): SettingsCategory? {
        val pages = categories.filterNot(::opensOwnScreen)
        return pages.firstOrNull { it.id == openId } ?: if (wide) pages.firstOrNull() else null
    }

    /** Back closes a page only where it covers the list. Otherwise it leaves Settings. */
    fun backCloses(shown: SettingsCategory?, wide: Boolean): Boolean = !wide && shown != null
}
