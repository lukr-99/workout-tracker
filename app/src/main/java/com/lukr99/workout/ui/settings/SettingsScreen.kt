package com.lukr99.workout.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lukr99.workout.domain.forPicker
import com.lukr99.workout.ui.LocationsViewModel
import com.lukr99.workout.ui.PlatformBackHandler
import com.lukr99.workout.ui.SettingsViewModel
import com.lukr99.workout.ui.i18n.LocalLanguage
import com.lukr99.workout.ui.i18n.SettingsText

/**
 * Settings, built to CodePrint's settings guide: a short list of categories, each with its own page.
 * On a phone they take turns; in a wide window they sit side by side ([SettingsNav]). There is no Save
 * button, because every change saves at once.
 */
@Composable
fun SettingsScreen(
    vm: SettingsViewModel,
    host: SettingsHost,
    locationsVm: LocationsViewModel,
    onOpenData: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
) {
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    var closedId by remember { mutableStateOf<String?>(null) }
    val listScroll = rememberScrollState()
    val categories = remember(host) { SettingsNav.categories(host::has) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = SettingsNav.isWide(maxWidth.value)
        val shown = SettingsNav.shownPage(openId, wide, categories)
        val closePage = {
            closedId = openId
            openId = null
        }
        PlatformBackHandler(enabled = SettingsNav.backCloses(shown, wide), onBack = closePage)

        val list = @Composable { modifier: Modifier ->
            SettingsCategoryList(
                categories = categories,
                selected = shown,
                wide = wide,
                problems = host.problems(),
                scroll = listScroll,
                focusOn = categories.firstOrNull { it.id == closedId },
                summary = { categorySummary(it, vm, host, locationsVm) },
                attention = { host.needsAttention(it) },
                onOpen = { if (SettingsNav.opensOwnScreen(it)) onOpenAbout() else openId = it.id },
                onBack = onBack,
                modifier = modifier,
            )
        }
        val page = @Composable { category: SettingsCategory, modifier: Modifier ->
            key(category) {
                SettingsCategoryPage(category, onBack = closePage.takeUnless { wide }, modifier = modifier) {
                    SettingsPageRows(category, vm, host, locationsVm, onOpenData, onOpenPrivacy)
                }
            }
        }
        val column = Modifier.widthIn(max = 760.dp).fillMaxWidth()
        when {
            wide -> Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                list(Modifier.width(300.dp))
                Box(Modifier.weight(1f)) { shown?.let { page(it, column) } }
            }
            shown != null -> page(shown, column.align(Alignment.TopCenter))
            else -> list(column.align(Alignment.TopCenter))
        }
    }

    host.Overlays()
}

/** The current state of [category] in one line: the platform's own, or the shared settings'. */
@Composable
private fun categorySummary(
    category: SettingsCategory,
    vm: SettingsViewModel,
    host: SettingsHost,
    locationsVm: LocationsViewModel,
): String {
    val language = LocalLanguage.current
    val settings by vm.settings.collectAsState()
    val locations by locationsVm.locations.collectAsState()
    return host.summary(category) ?: when (category) {
        SettingsCategory.Appearance -> SettingsSummaries.appearance(settings.themeMode, settings.accent, language)
        SettingsCategory.Workouts -> SettingsSummaries.workouts(settings.units, settings.defaultRestSeconds, language)
        SettingsCategory.Locations -> SettingsSummaries.locations(locations.forPicker().size, language)
        SettingsCategory.YourData -> SettingsText.summaryData.get(language)
        SettingsCategory.About -> SettingsSummaries.version(host.appVersion, language)
        else -> category.description.get(language)
    }
}
