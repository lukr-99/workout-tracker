package com.lukr99.workout.domain

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutTimeCapTest {
    private val zone = TimeZone.of("Europe/Prague")
    private val hour = 3_600_000L
    private val start = at("2026-12-01T18:05:30")

    private fun at(local: String): Long = LocalDateTime.parse(local).toInstant(zone).toEpochMilliseconds()

    private fun workout(vararg tickedAt: Long?) = WorkoutSession(
        startedAtUtc = start,
        entries = listOf(WorkoutEntry(exerciseId = "bench", strengthSets = tickedAt.map { StrengthSet(reps = 5, performedAtUtc = it) })),
    )

    @Test
    fun aWorkoutIsOverAfterExactlyOneDay() {
        assertFalse(WorkoutTimeCap.isOver(workout(), start + 24 * hour - 1))
        assertTrue(WorkoutTimeCap.isOver(workout(), start + 24 * hour))
        assertFalse(WorkoutTimeCap.isOver(workout().copy(status = WorkoutSessionStatus.Completed), start + 48 * hour))
    }

    @Test
    fun theClockStopsAtOneDay() {
        assertEquals(2 * hour, WorkoutTimeCap.elapsedMillis(start, start + 2 * hour))
        assertEquals(24 * hour, WorkoutTimeCap.elapsedMillis(start, start + 90 * hour))
        assertEquals(0, WorkoutTimeCap.elapsedMillis(start, start - hour))
    }

    @Test
    fun aFinishStaysBetweenTheStartTheCapAndNow() {
        val now = start + 50 * hour
        assertEquals(start + hour, WorkoutTimeCap.allowedFinish(workout(), start + hour, now))
        assertEquals(start, WorkoutTimeCap.allowedFinish(workout(), start - hour, now))
        assertEquals(start + 24 * hour, WorkoutTimeCap.allowedFinish(workout(), start + 30 * hour, now))
        assertEquals(start + hour, WorkoutTimeCap.allowedFinish(workout(), start + 3 * hour, now = start + hour))
    }

    @Test
    fun theLastTickedSetIsOfferedFirstAndLaterOnesAreIgnored() {
        assertEquals(start + 2 * hour, WorkoutTimeCap.suggestedFinish(workout(start + hour, start + 2 * hour, null, start + 60 * hour)))
        assertEquals(start + hour, WorkoutTimeCap.suggestedFinish(workout(null)))
    }

    @Test
    fun aTimeOfDayFindsItsDay() {
        assertEquals(at("2026-12-01T19:10:00"), WorkoutTimeCap.finishAt(start, 19, 10, zone))
        assertEquals(at("2026-12-02T00:30:00"), WorkoutTimeCap.finishAt(start, 0, 30, zone))
        assertEquals(at("2026-12-02T18:04:00"), WorkoutTimeCap.finishAt(start, 18, 4, zone))
        assertEquals("the start's own minute is the start, not a day later", start, WorkoutTimeCap.finishAt(start, 18, 5, zone))
    }

    @Test
    fun aPickedFinishLeavesNothingLaterInTheWorkout() {
        val finish = start + 2 * hour
        val saved = workout(start + hour, start + 60 * hour).completedAt(finish)

        assertEquals(finish, saved.endedAtUtc)
        assertEquals(finish, saved.completedDateUtc)
        assertEquals(listOf(start + hour, finish), saved.entries.single().strengthSets.map { it.performedAtUtc })
        assertEquals(finish, saved.entries.single().completedAtUtc)
    }
}
