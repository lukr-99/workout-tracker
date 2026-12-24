package com.lukr99.workout.domain

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * A workout lasts at most one day. One still running after that was forgotten, so its clock stops
 * at the cap and Ember asks when it really ended.
 */
object WorkoutTimeCap {
    const val MAX_MILLIS: Long = 24 * 60 * 60 * 1_000L

    private const val MINUTE_MILLIS = 60_000L
    private const val MINUTES_PER_DAY = 24 * 60

    /** The finish offered when no set was ticked, so there is nothing better to go by. */
    private const val FALLBACK_MILLIS = 60 * MINUTE_MILLIS

    fun isOver(session: WorkoutSession, now: Long): Boolean =
        session.status == WorkoutSessionStatus.Active && now - session.startedAtUtc >= MAX_MILLIS

    /** How long the workout has run, never more than the cap. */
    fun elapsedMillis(startedAtUtc: Long, now: Long): Long = (now - startedAtUtc).coerceIn(0, MAX_MILLIS)

    /** [finish] moved inside what the workout allows: not before its start, past the cap or in the future. */
    fun allowedFinish(session: WorkoutSession, finish: Long, now: Long): Long =
        session.startedAtUtc + elapsedMillis(session.startedAtUtc, minOf(finish, now))

    /** When the last set or exercise was ticked within the cap, or null when none was. */
    fun lastActivity(session: WorkoutSession): Long? = session.entries
        .flatMap { entry -> entry.strengthSets.map { it.performedAtUtc } + entry.completedAtUtc }
        .filterNotNull()
        .filter { it - session.startedAtUtc in 0..MAX_MILLIS }
        .maxOrNull()

    /** The finish to offer first: the last thing ticked, or an hour after the start. */
    fun suggestedFinish(session: WorkoutSession): Long =
        lastActivity(session) ?: (session.startedAtUtc + FALLBACK_MILLIS)

    /**
     * The first time the clock shows [hour]:[minute] from the start on. The cap is one day, so a time
     * of day is enough to name the finish, also for a workout that ran past midnight.
     */
    fun finishAt(startedAtUtc: Long, hour: Int, minute: Int, zone: TimeZone): Long {
        val start = Instant.fromEpochMilliseconds(startedAtUtc).toLocalDateTime(zone)
        val minutes = (hour * 60 + minute - (start.hour * 60 + start.minute)).mod(MINUTES_PER_DAY)
        val startOfMinute = startedAtUtc - startedAtUtc.mod(MINUTE_MILLIS)
        return (startOfMinute + minutes * MINUTE_MILLIS).coerceAtLeast(startedAtUtc)
    }
}
