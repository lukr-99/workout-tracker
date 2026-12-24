package com.lukr99.workout.ui.settings

/** Something that went wrong and is still wrong, shown above the category list. [category] can fix it. */
data class SettingsProblem(val category: SettingsCategory, val message: String)
