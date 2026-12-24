package com.lukr99.workout.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lukr99.workout.settings.LanguageSetting
import com.lukr99.workout.settings.ThemeMode
import com.lukr99.workout.settings.UnitSystem
import com.lukr99.workout.ui.LocationsViewModel
import com.lukr99.workout.ui.SettingsViewModel
import com.lukr99.workout.ui.components.FilterChip
import com.lukr99.workout.ui.components.Format
import com.lukr99.workout.ui.i18n.LocalLanguage
import com.lukr99.workout.ui.i18n.SettingsText

/** The rows of [category]'s page. Every setting is on exactly one page. */
@Composable
internal fun SettingsPageRows(
    category: SettingsCategory,
    vm: SettingsViewModel,
    host: SettingsHost,
    locationsVm: LocationsViewModel,
    onOpenData: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    when (category) {
        SettingsCategory.Appearance -> AppearanceRows(vm)
        SettingsCategory.Workouts -> {
            WorkoutsRows(vm)
            if (host.has(SettingsSlot.Catalog)) host.Rows(SettingsSlot.Catalog, onOpenPrivacy)
        }
        SettingsCategory.Locations -> {
            val locations by locationsVm.locations.collectAsState()
            LocationsSettings(
                locations = locations,
                onAddGym = { locationsVm.addGym(it) },
                onRename = locationsVm::rename,
                onArchive = { location, archived -> locationsVm.setArchived(location.id, archived) },
                hasLocationPermission = locationsVm::hasLocationPermission,
                onSetPosition = locationsVm::setPositionHere,
            )
        }
        SettingsCategory.HealthConnect -> host.Rows(SettingsSlot.HealthConnect, onOpenPrivacy)
        SettingsCategory.Claude -> host.Rows(SettingsSlot.Claude, onOpenPrivacy)
        SettingsCategory.YourData -> {
            val hasBackup = host.has(SettingsSlot.Backup)
            if (hasBackup) host.Rows(SettingsSlot.Backup, onOpenPrivacy)
            LinkRow(SettingsText.dataLink.text(), SettingsText.dataLinkHint.text(), first = !hasBackup, onClick = onOpenData)
        }
        SettingsCategory.Updates -> host.Rows(SettingsSlot.Updates, onOpenPrivacy)
        SettingsCategory.About -> Unit // Its row opens the About screen (SettingsNav.opensOwnScreen).
    }
}

@Composable
private fun AppearanceRows(vm: SettingsViewModel) {
    val settings by vm.settings.collectAsState()
    val language by vm.language.collectAsState()
    val lang = LocalLanguage.current
    SegmentedRow(
        SettingsText.theme.text(),
        SettingsText.themeHint.text(),
        options = listOf(ThemeMode.System, ThemeMode.Light, ThemeMode.Dark),
        selected = settings.themeMode,
        onSelect = vm::setTheme,
        optionLabel = { SettingsSummaries.themeLabel(it).get(lang) },
        first = true,
    )
    SegmentedRow(
        SettingsText.language.text(),
        SettingsText.languageHint.text(),
        options = LanguageSetting.entries,
        selected = language,
        onSelect = vm::setLanguage,
        optionLabel = {
            when (it) {
                LanguageSetting.System -> SettingsText.languageSystem
                LanguageSetting.English -> SettingsText.languageEnglish
                LanguageSetting.Czech -> SettingsText.languageCzech
            }.get(lang)
        },
    )
    ChoiceRow(SettingsText.accent.text(), SettingsText.accentHint.text(), settings.accent, vm::setAccent) { select ->
        AccentPicker(selected = settings.accent, onSelect = select, modifier = Modifier.padding(bottom = 12.dp))
    }
    ToggleRow(
        SettingsText.reduceMotion.text(),
        SettingsText.reduceMotionHint.text(),
        checked = settings.reduceMotion,
        onChange = vm::setReduceMotion,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkoutsRows(vm: SettingsViewModel) {
    val settings by vm.settings.collectAsState()
    val lang = LocalLanguage.current
    SegmentedRow(
        SettingsText.weightUnit.text(),
        SettingsText.weightUnitHint.text(),
        options = listOf(UnitSystem.Metric, UnitSystem.Imperial),
        selected = settings.units,
        onSelect = vm::setUnits,
        optionLabel = { SettingsSummaries.unitLabel(it).get(lang) },
        first = true,
    )
    ChoiceRow(SettingsText.defaultRest.text(), SettingsText.defaultRestHint.text(), settings.defaultRestSeconds, vm::setDefaultRest) { select ->
        FlowRow(
            Modifier.padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(60, 90, 120, 150, 180).forEach { seconds ->
                FilterChip(Format.clock(seconds), settings.defaultRestSeconds == seconds, { select(seconds) })
            }
        }
    }
}
