package com.lukr99.workout.domain

/**
 * Name ideas for a workout that is still called [DEFAULT_WORKOUT_NAME], built from what was done.
 * It works offline and from the session alone: the muscle groups with the most sets, the time of
 * day it started, the weekday and the exercise with the most sets.
 *
 * The domain has no text of its own, so this returns [NameIdea] values and the screen turns each
 * one into words in the app language.
 */
object WorkoutNameSuggestions {

    /** A broad muscle group, the way lifters name a day. */
    enum class Group { Push, Pull, Legs, Core, Arms, FullBody, Cardio }

    enum class TimeOfDay { Morning, Afternoon, Evening, Night }

    /** One name idea. Weekdays count from 1 (Monday) to 7 (Sunday), like ISO 8601. */
    sealed interface NameIdea {
        /** "Push day". */
        data class GroupDay(val group: Group) : NameIdea

        /** "Push and legs". */
        data class TwoGroups(val first: Group, val second: Group) : NameIdea

        /** "Morning push". */
        data class TimeGroup(val time: TimeOfDay, val group: Group) : NameIdea

        /** "Monday push". */
        data class DayGroup(val isoWeekday: Int, val group: Group) : NameIdea

        /** "Workout: Bench Press". */
        data class Exercise(val name: String) : NameIdea

        /** "Morning workout", for a session with no known muscle group. */
        data class TimeWorkout(val time: TimeOfDay) : NameIdea

        /** "Monday workout". */
        data class DayWorkout(val isoWeekday: Int) : NameIdea
    }

    /** True while the workout still has the name it was created with. Compares text, not a flag. */
    fun isDefaultName(name: String): Boolean = name.trim().ifBlank { DEFAULT_WORKOUT_NAME } == DEFAULT_WORKOUT_NAME

    fun timeOfDay(hour: Int): TimeOfDay = when (hour) {
        in 5..11 -> TimeOfDay.Morning
        in 12..16 -> TimeOfDay.Afternoon
        in 17..21 -> TimeOfDay.Evening
        else -> TimeOfDay.Night
    }

    /** The group a body part belongs to, or null for text it does not know. */
    fun groupOf(bodyPart: String): Group? {
        val part = bodyPart.trim().lowercase()
        if (part.isEmpty()) return null
        return when {
            "full" in part -> Group.FullBody
            "cardio" in part -> Group.Cardio
            listOf("chest", "shoulder", "delt", "tricep").any { it in part } -> Group.Push
            listOf("back", "lat", "bicep", "forearm", "trap").any { it in part } -> Group.Pull
            listOf("quad", "hamstring", "glute", "calf", "calves", "leg", "thigh").any { it in part } -> Group.Legs
            listOf("abs", "core").any { it in part } -> Group.Core
            "arm" in part -> Group.Arms
            else -> null
        }
    }

    /**
     * Up to [limit] ideas, best first, none repeated. [hour] is the local hour (0 to 23) and
     * [isoWeekday] the local weekday (1 is Monday) when the workout started.
     */
    fun build(session: WorkoutSession, hour: Int, isoWeekday: Int, limit: Int = 4): List<NameIdea> {
        val ranked = rankedGroups(session)
        val time = timeOfDay(hour)
        val day = isoWeekday.coerceIn(1, 7)
        val ideas = buildList {
            val top = ranked.firstOrNull()
            if (top != null) {
                val second = ranked.getOrNull(1)
                // A second group that did real work makes a better name than the top one alone.
                if (second != null && second.second * 10 >= top.second * 4 && !top.first.contains(second.first)) {
                    add(NameIdea.TwoGroups(top.first, second.first))
                } else {
                    add(NameIdea.GroupDay(top.first))
                }
                add(NameIdea.TimeGroup(time, top.first))
                add(NameIdea.DayGroup(day, top.first))
                topExercise(session)?.let { add(NameIdea.Exercise(it)) }
            } else {
                add(NameIdea.TimeWorkout(time))
                add(NameIdea.DayWorkout(day))
                topExercise(session)?.let { add(NameIdea.Exercise(it)) }
            }
        }
        return ideas.distinct().take(limit)
    }

    private fun Group.contains(other: Group) = this == Group.FullBody || other == Group.FullBody

    /** Groups with their set counts, most sets first. Ties keep the order the exercises were done in. */
    private fun rankedGroups(session: WorkoutSession): List<Pair<Group, Int>> {
        val counts = LinkedHashMap<Group, Int>()
        for (entry in session.entries.sortedBy { it.sortOrder }) {
            val group = (if (entry.entryType == ExerciseCategory.Cardio) Group.Cardio else groupOf(entry.exerciseSnapshotPrimaryBodyPart))
                ?: continue
            counts[group] = (counts[group] ?: 0) + weight(entry)
        }
        return counts.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }

    /** Sets that were done, or 1 for an exercise with none (a cardio entry, or a workout that ticked nothing). */
    private fun weight(entry: WorkoutEntry): Int =
        entry.strengthSets.count { it.performedAtUtc != null }.coerceAtLeast(1)

    private fun topExercise(session: WorkoutSession): String? =
        session.entries
            .filter { it.exerciseSnapshotName.isNotBlank() }
            .maxByOrNull { weight(it) }
            ?.exerciseSnapshotName
            ?.trim()
}
