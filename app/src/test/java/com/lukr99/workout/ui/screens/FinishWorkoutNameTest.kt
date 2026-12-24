package com.lukr99.workout.ui.screens

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukr99.workout.domain.DEFAULT_WORKOUT_NAME
import com.lukr99.workout.domain.StrengthSet
import com.lukr99.workout.domain.WorkoutEntry
import com.lukr99.workout.domain.WorkoutSession
import com.lukr99.workout.settings.UnitSystem
import com.lukr99.workout.ui.theme.WorkoutTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The finish sheet offers names for a workout that still has the default one, and only then. */
@RunWith(AndroidJUnit4::class)
// A plain Application: WorkoutApp.onCreate starts Room work that leaks into the next test (docs/pitfalls.md).
@Config(sdk = [34], application = android.app.Application::class)
class FinishWorkoutNameTest {
    @get:Rule
    val compose = createComposeRule()

    private val chestDay = listOf(
        WorkoutEntry(
            exerciseId = "bench",
            exerciseSnapshotName = "Bench press",
            exerciseSnapshotPrimaryBodyPart = "Chest",
            strengthSets = List(4) { StrengthSet(reps = 8, weightKg = 80.0, performedAtUtc = 1L) },
        ),
    )

    private var pickedName: String? = "unset"

    private fun show(name: String) {
        pickedName = "unset"
        compose.setContent {
            WorkoutTheme(dark = true) {
                FinishWorkoutSheet(
                    session = WorkoutSession(name = name, startedAtUtc = 0L, entries = chestDay),
                    template = null,
                    units = UnitSystem.Metric,
                    nowUtcMillis = 40 * 60_000L,
                    onFinish = { _, _, _, workoutName, _ -> pickedName = workoutName },
                    onDismiss = {},
                )
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun tappingASuggestionNamesTheWorkout() {
        show(DEFAULT_WORKOUT_NAME)

        compose.onNodeWithText("Push day").assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithText("Finish").performSemanticsAction(SemanticsActions.OnClick)

        assertEquals("Push day", pickedName)
    }

    @Test
    fun aTypedNameWins() {
        show(DEFAULT_WORKOUT_NAME)

        compose.onNodeWithContentDescription("Workout name").performTextInput("Arm day with Sam")
        compose.onNodeWithText("Finish").performSemanticsAction(SemanticsActions.OnClick)

        assertEquals("Arm day with Sam", pickedName)
    }

    @Test
    fun leavingItEmptyKeepsTheDefaultName() {
        show(DEFAULT_WORKOUT_NAME)

        compose.onNodeWithText("Finish").performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(null, pickedName)
    }

    @Test
    fun tappingASelectedSuggestionClearsIt() {
        show(DEFAULT_WORKOUT_NAME)

        compose.onNodeWithText("Push day").performSemanticsAction(SemanticsActions.OnClick)
        // The field now shows the same text, so take the chip, which comes first.
        compose.onAllNodesWithText("Push day")[0].performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithText("Finish").performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(null, pickedName)
    }

    @Test
    fun aWorkoutThatWasNamedGetsNoPrompt() {
        show("Push day")

        assertTrue(compose.onAllNodesWithText("NAME THIS WORKOUT").fetchSemanticsNodes().isEmpty())
        compose.onNodeWithText("Finish").performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(null, pickedName)
    }
}
