package com.lukr99.workout.ui.settings

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.activity.ComponentActivity
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.lukr99.workout.data.claude.FixedSettingsStore
import com.lukr99.workout.data.document.DocumentDatabase
import com.lukr99.workout.data.document.DocumentDevicePrefs
import com.lukr99.workout.data.document.DocumentWorkoutRepository
import com.lukr99.workout.data.document.FakeDocumentStore
import com.lukr99.workout.ui.AppTags
import com.lukr99.workout.ui.LocationsViewModel
import com.lukr99.workout.ui.SettingsViewModel
import com.lukr99.workout.ui.theme.WorkoutTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Moving between the category list and its pages, what survives it, and how it looks. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// A plain Application: WorkoutApp.onCreate starts Room work that leaks into the next test (docs/pitfalls.md).
@Config(sdk = [34], qualifiers = RobolectricDeviceQualifiers.Pixel7, application = android.app.Application::class)
class SettingsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val database = DocumentDatabase(FakeDocumentStore().asStore())
    private val prefs = DocumentDevicePrefs(database)
    private val vm = SettingsViewModel(FixedSettingsStore(), prefs)
    private val locationsVm = LocationsViewModel(DocumentWorkoutRepository(database), prefs)
    private var left = 0
    private var aboutOpened = 0

    @Composable
    private fun Screen(host: SettingsHost = FakeSettingsHost(), dark: Boolean = true, fontScale: Float = 1f) {
        WorkoutTheme(dark = dark) {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    androidx.compose.foundation.layout.Box(Modifier.padding(horizontal = 18.dp).padding(top = 12.dp)) {
                        SettingsScreen(vm, host, locationsVm, {}, {}, { aboutOpened++ }, { left++ })
                    }
                }
            }
        }
    }

    private fun open(id: String) = compose.onNodeWithTag(AppTags.settingsCategory(id)).performScrollTo().performClick()

    private fun pressBack() = compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }

    @Test
    fun aChangeIsSavedAndShowsInTheListAfterBack() {
        compose.setContent { Screen() }
        compose.onNodeWithText("Kilograms, rest 2:00").assertIsDisplayed()

        open("workouts")
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Pounds").performClick()
        compose.mainClock.advanceTimeBy(400)
        compose.onNodeWithText("✓ Saved").assertIsDisplayed()
        compose.mainClock.autoAdvance = true
        compose.onNodeWithTag(AppTags.SETTINGS_BACK).performClick()

        compose.onNodeWithText("Pounds, rest 2:00").assertIsDisplayed()
        open("claude")
        compose.onNodeWithTag(AppTags.settingsPage("claude")).assertIsDisplayed()
    }

    @Test
    fun systemBackClosesThePageBeforeLeavingSettings() {
        compose.setContent { Screen() }
        open("updates")
        compose.onNodeWithTag(AppTags.settingsPage("updates")).assertIsDisplayed()

        pressBack()

        compose.onNodeWithTag(AppTags.SETTINGS_LIST).assertIsDisplayed()
        assertEquals(0, left)
    }

    @Test
    fun rotationKeepsTheOpenPage() {
        val tester = StateRestorationTester(compose)
        tester.setContent { Screen() }
        open("locations")

        tester.emulateSavedInstanceStateRestore()

        compose.onNodeWithTag(AppTags.settingsPage("locations")).assertIsDisplayed()
    }

    @Test
    fun aboutOpensItsOwnScreen() {
        compose.setContent { Screen() }
        open("about")
        assertEquals(1, aboutOpened)
        compose.onNodeWithTag(AppTags.SETTINGS_LIST).assertIsDisplayed()
    }

    @Test
    fun aProblemsButtonOpensThePageThatHelps() {
        compose.setContent { Screen(FakeSettingsHost(problem = true)) }
        compose.onNodeWithText("Open").performClick()
        compose.onNodeWithTag(AppTags.settingsPage("data")).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1000dp-h700dp-mdpi")
    fun aWideWindowShowsTheListAndAPage() {
        compose.setContent { Screen() }
        compose.onNodeWithTag(AppTags.settingsPage("appearance")).assertIsDisplayed()
        compose.onNodeWithTag(AppTags.settingsCategory("appearance")).assertIsSelected()

        open("workouts")

        compose.onNodeWithTag(AppTags.settingsPage("workouts")).assertIsDisplayed()
        compose.onNodeWithTag(AppTags.SETTINGS_LIST).assertIsDisplayed()
        capture("settings_wide_dark")
    }

    @Test fun listDark() { compose.setContent { Screen() }; capture("settings_list_dark") }

    @Test fun listLight() { compose.setContent { Screen(dark = false) }; capture("settings_list_light") }

    @Test
    fun listWithAProblemAndAnUpdate() {
        compose.setContent { Screen(FakeSettingsHost(waiting = true, problem = true), dark = false) }
        capture("settings_list_attention_light")
    }

    @Test fun listAtDoubleTextSize() { compose.setContent { Screen(fontScale = 2f) }; capture("settings_list_large_text_dark") }

    @Test fun pageDark() { compose.setContent { Screen() }; open("appearance"); capture("settings_page_dark") }

    @Test fun pageLight() { compose.setContent { Screen(dark = false) }; open("appearance"); capture("settings_page_light") }

    private fun capture(name: String) {
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")
    }
}
