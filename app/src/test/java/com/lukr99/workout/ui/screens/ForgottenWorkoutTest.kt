package com.lukr99.workout.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.lukr99.workout.data.claude.FixedSettingsStore
import com.lukr99.workout.data.document.DocumentDatabase
import com.lukr99.workout.data.document.DocumentDevicePrefs
import com.lukr99.workout.data.document.DocumentWorkoutRepository
import com.lukr99.workout.data.document.FakeDocumentStore
import com.lukr99.workout.data.services.WorkoutInsightsService
import com.lukr99.workout.domain.StrengthSet
import com.lukr99.workout.domain.WorkoutEntry
import com.lukr99.workout.domain.WorkoutSession
import com.lukr99.workout.domain.WorkoutSessionStatus
import com.lukr99.workout.settings.UnitSystem
import com.lukr99.workout.ui.LiveWorkoutViewModel
import com.lukr99.workout.ui.LocationsViewModel
import com.lukr99.workout.ui.components.Format
import com.lukr99.workout.ui.theme.WorkoutTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A workout left running for more than a day asks when it ended, and is saved with that time. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// A plain Application: WorkoutApp.onCreate starts Room work that leaks into the next test (docs/pitfalls.md).
@Config(sdk = [34], qualifiers = RobolectricDeviceQualifiers.Pixel7, application = android.app.Application::class)
class ForgottenWorkoutTest {
    @get:Rule
    val compose = createComposeRule()

    private val hour = 3_600_000L
    private val database = DocumentDatabase(FakeDocumentStore().asStore())
    private val repo = DocumentWorkoutRepository(database)
    private val vm = LiveWorkoutViewModel(repo, FixedSettingsStore(), WorkoutInsightsService(repo))
    private val locationsVm = LocationsViewModel(repo, DocumentDevicePrefs(database))

    private fun running(startedAt: Long, sets: Boolean = true) = WorkoutSession(
        id = "w1",
        name = "Push day",
        startedAtUtc = startedAt,
        entries = if (!sets) emptyList() else listOf(
            WorkoutEntry(
                exerciseId = "bench",
                exerciseSnapshotName = "Bench press",
                strengthSets = listOf(StrengthSet(reps = 8, weightKg = 80.0, performedAtUtc = startedAt + hour)),
            ),
        ),
    )

    private fun showLive(session: WorkoutSession) {
        runBlocking { repo.saveWorkoutSession(session) }
        compose.setContent {
            WorkoutTheme(dark = true) {
                LiveWorkoutScreen(vm = vm, locationsVm = locationsVm, units = UnitSystem.Metric, onClose = {}, onEditExercise = {})
            }
        }
        compose.waitUntil(5_000) { vm.draft.value != null }
        compose.waitForIdle()
    }

    private fun saved(): WorkoutSession = runBlocking { repo.getSession("w1")!! }

    @Test
    fun openingItAsksAndSavesTheFinishThatWasPicked() {
        val start = System.currentTimeMillis() - 50 * hour
        showLive(running(start))

        compose.onNodeWithText("When did you finish?").assertIsDisplayed()
        compose.onNodeWithText("Last set, ${Format.clockTime(start + hour)}").assertIsDisplayed()
        captureScreenRoboImage("src/test/screenshots/finish_forgotten_dark.png")
        compose.onNodeWithText("1.5 hours").performSemanticsAction(SemanticsActions.OnClick)
        compose.onAllNodesWithText("Finish")[1].performSemanticsAction(SemanticsActions.OnClick)
        compose.waitUntil(5_000) { saved().status == WorkoutSessionStatus.Completed }

        assertEquals(start + 90 * 60_000L, saved().endedAtUtc)
        assertEquals(90 * 60L, saved().durationSeconds)
    }

    @Test
    fun aWorkoutFromTodayIsNotAskedAbout() {
        showLive(running(System.currentTimeMillis() - 2 * hour))

        assertTrue(compose.onAllNodesWithText("When did you finish?").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun itOpensByItselfOnlyOnce() {
        val now = 100 * hour
        assertTrue(vm.shouldOpenForFinishTime(running(startedAt = 0), now))
        assertFalse(vm.shouldOpenForFinishTime(running(startedAt = 0), now))
        assertFalse(vm.shouldOpenForFinishTime(running(startedAt = 0, sets = false).copy(id = "w2"), now))
        assertFalse(vm.shouldOpenForFinishTime(running(startedAt = now - hour).copy(id = "w3"), now))
    }

    @Test
    fun aForgottenWorkoutWithNoExercisesMakesRoomForANewOne() {
        val start = System.currentTimeMillis() - 50 * hour
        runBlocking { repo.saveWorkoutSession(running(start, sets = false)) }

        vm.startOrResume()
        compose.waitUntil(5_000) { vm.draft.value != null }

        assertEquals(WorkoutSessionStatus.Discarded, saved().status)
        assertEquals(24 * hour, saved().endedAtUtc!! - start)
        assertTrue(vm.draft.value!!.startedAtUtc > start + 24 * hour)
    }
}
