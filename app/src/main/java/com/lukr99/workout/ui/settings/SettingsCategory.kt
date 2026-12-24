package com.lukr99.workout.ui.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.ui.graphics.vector.ImageVector
import com.lukr99.workout.ui.i18n.Msg
import com.lukr99.workout.ui.i18n.SettingsText

/**
 * The Settings categories in list order, as CodePrint's settings guide wants it: appearance, the
 * app's own, data, updates, about. [id] is stable: it names the open page in saved state and in test
 * tags, so never reuse or rename one.
 */
enum class SettingsCategory(val id: String, val title: Msg, val description: Msg, val icon: ImageVector) {
    Appearance("appearance", SettingsText.appearanceTitle, SettingsText.appearanceSummary, Icons.Rounded.Palette),
    Workouts("workouts", SettingsText.workoutsTitle, SettingsText.workoutsSummary, Icons.Rounded.FitnessCenter),
    Locations("locations", SettingsText.locationsTitle, SettingsText.locationsSummary, Icons.Rounded.Place),
    HealthConnect("health", SettingsText.healthConnectTitle, SettingsText.healthConnectSummary, Icons.Rounded.Favorite),
    Claude("claude", SettingsText.claudeTitle, SettingsText.claudeSummary, Icons.Rounded.AutoAwesome),
    YourData("data", SettingsText.yourDataTitle, SettingsText.yourDataSummary, Icons.Rounded.Storage),
    Updates("updates", SettingsText.updatesTitle, SettingsText.updatesSummary, Icons.Rounded.SystemUpdate),
    About("about", SettingsText.aboutLink, SettingsText.aboutSummary, Icons.Rounded.Info),
}
