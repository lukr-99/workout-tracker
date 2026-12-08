package com.lukr99.workout.ui.i18n

import com.lukr99.workout.domain.WorkoutNameSuggestions.Group
import com.lukr99.workout.domain.WorkoutNameSuggestions.NameIdea
import com.lukr99.workout.domain.WorkoutNameSuggestions.TimeOfDay
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutNameIdeaTextTest {

    @Test
    fun english_readsLikeAWorkoutName() {
        assertEquals("Push day", NameIdea.GroupDay(Group.Push).label(Language.English))
        assertEquals("Push and legs", NameIdea.TwoGroups(Group.Push, Group.Legs).label(Language.English))
        assertEquals("Morning pull", NameIdea.TimeGroup(TimeOfDay.Morning, Group.Pull).label(Language.English))
        assertEquals("Monday push", NameIdea.DayGroup(1, Group.Push).label(Language.English))
        assertEquals("Workout: Bench Press", NameIdea.Exercise("Bench Press").label(Language.English))
        assertEquals("Evening workout", NameIdea.TimeWorkout(TimeOfDay.Evening).label(Language.English))
        assertEquals("Sunday workout", NameIdea.DayWorkout(7).label(Language.English))
    }

    @Test
    fun czech_hasItsOwnWordOrder() {
        assertEquals("Den nohou", NameIdea.GroupDay(Group.Legs).label(Language.Czech))
        assertEquals("Push a nohy", NameIdea.TwoGroups(Group.Push, Group.Legs).label(Language.Czech))
        assertEquals("Pull, ráno", NameIdea.TimeGroup(TimeOfDay.Morning, Group.Pull).label(Language.Czech))
        assertEquals("Nohy, pátek", NameIdea.DayGroup(5, Group.Legs).label(Language.Czech))
        assertEquals("Ráno, trénink", NameIdea.TimeWorkout(TimeOfDay.Morning).label(Language.Czech))
    }
}
