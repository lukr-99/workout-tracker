package com.lukr99.workout.domain

import com.lukr99.workout.domain.WorkoutNameSuggestions.Group
import com.lukr99.workout.domain.WorkoutNameSuggestions.NameIdea
import com.lukr99.workout.domain.WorkoutNameSuggestions.TimeOfDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutNameSuggestionsTest {

    private fun entry(name: String, part: String, sets: Int, order: Int = 0, category: ExerciseCategory = ExerciseCategory.Strength) = WorkoutEntry(
        exerciseId = name,
        exerciseSnapshotName = name,
        exerciseSnapshotPrimaryBodyPart = part,
        sortOrder = order,
        entryType = category,
        strengthSets = List(sets) { StrengthSet(reps = 8, weightKg = 50.0, performedAtUtc = 1L) },
    )

    private fun session(vararg entries: WorkoutEntry) = WorkoutSession(name = DEFAULT_WORKOUT_NAME, entries = entries.toList())

    @Test
    fun isDefaultName_comparesTheName() {
        assertTrue(WorkoutNameSuggestions.isDefaultName(DEFAULT_WORKOUT_NAME))
        assertTrue(WorkoutNameSuggestions.isDefaultName("  "))
        assertFalse(WorkoutNameSuggestions.isDefaultName("Push day"))
        assertFalse(WorkoutNameSuggestions.isDefaultName("Quick Workout 2"))
    }

    @Test
    fun timeOfDay_splitsTheDay() {
        assertEquals(TimeOfDay.Night, WorkoutNameSuggestions.timeOfDay(3))
        assertEquals(TimeOfDay.Morning, WorkoutNameSuggestions.timeOfDay(5))
        assertEquals(TimeOfDay.Afternoon, WorkoutNameSuggestions.timeOfDay(12))
        assertEquals(TimeOfDay.Evening, WorkoutNameSuggestions.timeOfDay(19))
        assertEquals(TimeOfDay.Night, WorkoutNameSuggestions.timeOfDay(23))
    }

    @Test
    fun groupOf_mapsBodyPartsAndIgnoresUnknownText() {
        assertEquals(Group.Push, WorkoutNameSuggestions.groupOf("Chest"))
        assertEquals(Group.Push, WorkoutNameSuggestions.groupOf("triceps"))
        assertEquals(Group.Pull, WorkoutNameSuggestions.groupOf("Back"))
        assertEquals(Group.Legs, WorkoutNameSuggestions.groupOf("Hamstrings"))
        assertEquals(Group.Core, WorkoutNameSuggestions.groupOf("Abs"))
        assertEquals(Group.FullBody, WorkoutNameSuggestions.groupOf("Full Body"))
        assertNull(WorkoutNameSuggestions.groupOf("Neck"))
        assertNull(WorkoutNameSuggestions.groupOf(""))
    }

    @Test
    fun build_oneGroupGivesDayTimeWeekdayAndTopExercise() {
        val s = session(entry("Bench Press", "Chest", 4), entry("Overhead Press", "Shoulders", 3, order = 1))

        val ideas = WorkoutNameSuggestions.build(s, hour = 8, isoWeekday = 1)

        assertEquals(
            listOf(
                NameIdea.GroupDay(Group.Push),
                NameIdea.TimeGroup(TimeOfDay.Morning, Group.Push),
                NameIdea.DayGroup(1, Group.Push),
                NameIdea.Exercise("Bench Press"),
            ),
            ideas,
        )
    }

    @Test
    fun build_twoBigGroupsMakeACombinedName() {
        val s = session(entry("Squat", "Quads", 4), entry("Row", "Back", 3, order = 1), entry("Curl", "Biceps", 1, order = 2))

        val first = WorkoutNameSuggestions.build(s, hour = 18, isoWeekday = 5).first()

        assertEquals(NameIdea.TwoGroups(Group.Legs, Group.Pull), first)
    }

    @Test
    fun build_aSmallSecondGroupIsLeftOut() {
        val s = session(entry("Squat", "Quads", 10), entry("Crunch", "Abs", 1, order = 1))

        assertEquals(NameIdea.GroupDay(Group.Legs), WorkoutNameSuggestions.build(s, 10, 2).first())
    }

    @Test
    fun build_withoutKnownBodyPartsFallsBackToTimeAndWeekday() {
        val s = session(entry("Mystery", "", 3))

        val ideas = WorkoutNameSuggestions.build(s, hour = 20, isoWeekday = 7)

        assertEquals(
            listOf(NameIdea.TimeWorkout(TimeOfDay.Evening), NameIdea.DayWorkout(7), NameIdea.Exercise("Mystery")),
            ideas,
        )
    }

    @Test
    fun build_emptyWorkoutStillOffersTimeAndWeekday() {
        val ideas = WorkoutNameSuggestions.build(session(), hour = 7, isoWeekday = 3)

        assertEquals(listOf(NameIdea.TimeWorkout(TimeOfDay.Morning), NameIdea.DayWorkout(3)), ideas)
    }

    @Test
    fun build_cardioEntriesCountAsCardio() {
        val s = session(entry("Treadmill", "Legs", 0, category = ExerciseCategory.Cardio))

        assertEquals(NameIdea.GroupDay(Group.Cardio), WorkoutNameSuggestions.build(s, 6, 4).first())
    }

    @Test
    fun build_respectsTheLimit() {
        val s = session(entry("Bench Press", "Chest", 4))

        assertEquals(2, WorkoutNameSuggestions.build(s, 8, 1, limit = 2).size)
    }
}
