package com.lukr99.workout.domain

/**
 * What changed in each release, for the card on Home. Add a note with the release's `versionCode`
 * when you release (docs/RELEASING.md): three to five short lines a user would notice. The full
 * list stays in CHANGELOG.md.
 */
object WhatsNew {

    val notes: List<WhatsNewNote> = listOf(
        WhatsNewNote(
            versionCode = 19,
            title = "New in Ember",
            lines = listOf(
                "If you forget to finish a workout, Ember asks after a day when it ended.",
                "Settings is a short list now. Tap a category to open its page.",
                "Each row in Settings says what it is set to, and marks a waiting update or a problem.",
            ),
        ),
        WhatsNewNote(
            versionCode = 18,
            title = "New in Ember",
            lines = listOf(
                "Ember speaks Czech. Pick it in Settings, Appearance, Language.",
                "Choose an accent colour for buttons and highlights in Settings, Appearance.",
                "Finish a workout with the default name and Ember suggests a few names to tap.",
                "Settings, About Ember shows the version, credits and where to send feedback.",
            ),
        ),
        WhatsNewNote(
            versionCode = 17,
            title = "New in Ember",
            lines = listOf(
                "Claude can read your workouts and runs when you allow it. See Settings, Claude.",
                "Ember asks before it shares anything, and the shared copy is deleted after 30 minutes.",
                "Templates and exercises Claude proposes show on Home. Accept or reject them there.",
            ),
        ),
        WhatsNewNote(
            versionCode = 16,
            title = "New in Ember",
            lines = listOf(
                "Turning your phone no longer closes the workout and jumps back to Home.",
                "The open screen and tab stay where you left them.",
            ),
        ),
        WhatsNewNote(
            versionCode = 15,
            title = "New in Ember",
            lines = listOf(
                "Muscle recovery follows research now: each muscle recovers at its own speed.",
                "A switch on the Progress map shows hard sets per muscle this week.",
                "The info button on the map explains the counts and links the studies.",
                "Bodyweight exercises get a Most reps ever record.",
            ),
        ),
        WhatsNewNote(
            versionCode = 14,
            title = "New in Ember",
            lines = listOf(
                "OK on the set number pad keeps what you typed and takes you back to the workout.",
                "It no longer ticks the set. Tick the check on the row when you finish the set.",
            ),
        ),
        WhatsNewNote(
            versionCode = 13,
            title = "New in Ember",
            lines = listOf(
                "Pick a gym, Home or Outdoors for each workout. Set it up in Settings, Locations.",
                "Track an exercise per gym, so each gym keeps its own numbers.",
                "Gym notes, like \"seat 4\", show on an exercise at that gym.",
                "Compare gyms on the progress chart with the This gym / All gyms switch.",
                "Save a gym's position and Ember picks it when you start a workout there.",
            ),
        ),
        WhatsNewNote(
            versionCode = 12,
            title = "New in Ember",
            lines = listOf(
                "Tap a day in the week strip on Home to open its workout or run.",
                "New set tags: Finisher, Explosive, Slow down and Slow up.",
                "Share a workout as text, or as a new image that lists your exercises.",
                "Checking for updates works again.",
            ),
        ),
        WhatsNewNote(
            versionCode = 11,
            title = "New in Ember",
            lines = listOf(
                "Repeat a past workout, or switch to a template, from an empty workout.",
                "Exercises you have not reached fold up. Tap one to open it.",
                "Duplicate a set, and log effort as reps left in the tank.",
                "Drag to reorder a template, and see how long its plan takes.",
                "A new live run card, light maps, and GPS status before you start.",
            ),
        ),
        WhatsNewNote(
            versionCode = 10,
            title = "New in Ember",
            lines = listOf(
                "A new look: warmer colours, new fonts, and a new Home, Library, Runs and Progress.",
                "Settings is one page. Tap a chip at the top to jump to a section.",
                "Templates can plan sets, a rep range, rest and supersets for each exercise.",
                "Notes you can see while you lift, and how-to steps for each exercise.",
            ),
        ),
    )

    /**
     * The note to show, or null. [lastSeen] is the version whose note was last dismissed, or null
     * when none was. A fresh install shows nothing: there is nothing new to someone who just
     * arrived. Updating past several releases shows the newest note only.
     */
    fun due(lastSeen: Int?, current: Int, freshInstall: Boolean, all: List<WhatsNewNote> = notes): WhatsNewNote? {
        if (lastSeen == null && freshInstall) return null
        val after = lastSeen ?: 0
        return all.filter { it.versionCode in (after + 1)..current }.maxByOrNull { it.versionCode }
    }
}
