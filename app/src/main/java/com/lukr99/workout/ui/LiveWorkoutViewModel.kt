package com.lukr99.workout.ui

import com.lukr99.workout.domain.nowMillis
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import com.lukr99.workout.data.WorkoutRepository
import com.lukr99.workout.data.NoPlaceSuggester
import com.lukr99.workout.data.PlaceSuggester
import com.lukr99.workout.data.services.WorkoutInsightsService
import com.lukr99.workout.domain.Estimates
import com.lukr99.workout.domain.Exercise
import com.lukr99.workout.domain.ExerciseFilter
import com.lukr99.workout.domain.PreviousEntryNote
import com.lukr99.workout.domain.SetTag
import com.lukr99.workout.domain.StrengthSet
import com.lukr99.workout.domain.WorkoutEntry
import com.lukr99.workout.domain.WorkoutSession
import com.lukr99.workout.domain.WorkoutTimeCap
import com.lukr99.workout.domain.WorkoutSessionStatus
import com.lukr99.workout.domain.WorkoutTemplate
import com.lukr99.workout.domain.positionOfferFor
import com.lukr99.workout.domain.startLocationSwitch
import com.lukr99.workout.settings.DevicePrefs
import com.lukr99.workout.domain.completedAt
import com.lukr99.workout.domain.effectiveTags
import com.lukr99.workout.domain.repeating
import com.lukr99.workout.domain.replacedWith
import com.lukr99.workout.domain.setIdsMarkedDone
import com.lukr99.workout.domain.switchedTo
import com.lukr99.workout.domain.withEntriesAdded
import com.lukr99.workout.domain.withEntry
import com.lukr99.workout.domain.withEntryFinished
import com.lukr99.workout.domain.withEntryMoved
import com.lukr99.workout.domain.withEntryStarted
import com.lukr99.workout.domain.withRepsInReserve
import com.lukr99.workout.domain.withSet
import com.lukr99.workout.domain.withSetAdded
import com.lukr99.workout.domain.withSetDone
import com.lukr99.workout.domain.withSetDuplicated
import com.lukr99.workout.domain.withTagToggled
import com.lukr99.workout.domain.withUntickedSets
import com.lukr99.workout.domain.withWeightUnitToggled
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The live logging loop (Phase 2's highest-priority screen). Holds an in-memory working draft of the
 * active session so steppers stay responsive; flushes to the repository on structural changes, on
 * marking a set done, and on finish/discard — so a live session survives app restarts. All data
 * rules stay in the repository; this only orchestrates edits and the rest timer.
 */
class LiveWorkoutViewModel(
    private val repo: WorkoutRepository,
    private val settings: com.lukr99.workout.settings.SettingsStore,
    private val insights: WorkoutInsightsService,
    private val suggester: PlaceSuggester = NoPlaceSuggester,
    private val prefs: DevicePrefs? = null,
) : ViewModel() {

    /** Live snapshot of the user's default rest, refreshed from DataStore. */
    private var defaultRest = 120
    init {
        viewModelScope.launch { settings.settings.collect { defaultRest = it.defaultRestSeconds } }
    }

    private val draftState = MutableStateFlow<WorkoutSession?>(null)
    val draft: StateFlow<WorkoutSession?> = draftState.asStateFlow()

    private val doneSetIdsState = MutableStateFlow<Set<String>>(emptySet())
    val doneSetIds: StateFlow<Set<String>> = doneSetIdsState.asStateFlow()

    private val restTimer = RestTimer(viewModelScope)
    val rest: StateFlow<RestState> = restTimer.state

    /** Fires when a just-completed set beats a stored record; the screen renders the PR treatment. */
    private var prEventSequence = 0L
    private val prEventState = MutableStateFlow<PrEvent?>(null)
    val prEvent: StateFlow<PrEvent?> = prEventState.asStateFlow()
    fun consumePrEvent() { prEventState.value = null }

    /** "Track this exercise separately per gym?", asked at most once per exercise per workout. */
    private val splitPromptState = MutableStateFlow<SplitPrompt?>(null)
    val splitPrompt: StateFlow<SplitPrompt?> = splitPromptState.asStateFlow()
    private val splitPrompts = SplitPrompts(repo)

    /** Bumped when an exercise changes how its history is read, so "last time" reloads. */
    private val historyVersion = MutableStateFlow(0)

    /** A one-shot progression rationale to surface (toast) after an exercise is added with a suggestion. */
    private val suggestionState = MutableStateFlow<String?>(null)
    val suggestion: StateFlow<String?> = suggestionState.asStateFlow()
    fun consumeSuggestion() { suggestionState.value = null }

    /** Non-archived catalog for the add-exercise picker. */
    val exercises: StateFlow<List<Exercise>> =
        repo.observeExercises().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Every catalog row by id, archived included, so a logged exercise always finds its notes. */
    val catalogById: StateFlow<Map<String, Exercise>> =
        repo.observeExercises(ExerciseFilter(includeArchived = true))
            .map { rows -> rows.associateBy(Exercise::id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    /** Read-only look-ups into earlier workouts, for the sheets (history, recents, last time). */
    val history = EntryHistory(repo, insights)
    val templates = TemplateSync(repo)

    /**
     * The live workout's id, exercise ids and location; "last time" data reloads only when these
     * change, so moving the workout to another gym refreshes it.
     */
    private val onScreen = combine(draftState, historyVersion) { session, version ->
        session?.let { OnScreen(it.id, it.entries.map(WorkoutEntry::exerciseId).toSet(), it.locationId, version) }
    }.distinctUntilChanged()

    /** "Last time" notes for the exercises in the live session. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val previousNotes: StateFlow<Map<String, PreviousEntryNote>> =
        onScreen.mapLatest { key -> key?.let { history.notes(it.exerciseIds, it.sessionId, it.locationId) }.orEmpty() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    private val locationNotesVersion = MutableStateFlow(0)

    /** Machine notes at the live workout's location, by exercise id. Empty while the location is unknown. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val locationNotes: StateFlow<Map<String, String>> =
        combine(onScreen, locationNotesVersion) { key, _ -> key }
            .mapLatest { key -> key?.locationId?.let { repo.getLocationNotes(key.exerciseIds, it) }.orEmpty() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    /** Saves the machine note for [exerciseId] at [locationId], the gym the sheet was opened for. A blank note clears it. */
    fun setLocationNote(exerciseId: String, locationId: String, text: String) {
        viewModelScope.launch {
            repo.saveLocationNote(exerciseId, locationId, text)
            locationNotesVersion.update { it + 1 }
        }
    }

    /** Last time's sets for the exercises in the live session, for each set row's "Previous". */
    @OptIn(ExperimentalCoroutinesApi::class)
    val previousSets: StateFlow<Map<String, List<StrengthSet>>> =
        onScreen.mapLatest { key -> key?.let { history.lastSets(it.exerciseIds, it.locationId) }.orEmpty() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    private val persistMutex = Mutex()
    private var persistJob: Job? = null
    private var finalizing = false

    /** Ensure a live session exists (resumes an existing one) and load it into the draft. */
    fun startOrResume(templateId: String? = null) {
        viewModelScope.launch {
            dropForgottenEmptyWorkout()
            val resuming = repo.getActiveSession() != null
            val session = repo.createWorkoutSession(templateId = templateId)
            draftState.value = session
            doneSetIdsState.value = session.setIdsMarkedDone
            if (!resuming) suggestLocation()
        }
    }

    /** A forgotten workout with no exercises holds nothing to ask about, so a new start replaces it. */
    private suspend fun dropForgottenEmptyWorkout() {
        val now = nowMillis()
        val forgotten = repo.getActiveSession()?.takeIf { it.entries.isEmpty() && WorkoutTimeCap.isOver(it, now) } ?: return
        repo.saveWorkoutSession(
            forgotten.copy(
                status = WorkoutSessionStatus.Discarded,
                endedAtUtc = WorkoutTimeCap.allowedFinish(forgotten, now, now),
            ),
        )
    }

    private var openedForFinishTime: String? = null

    /**
     * True the first time a forgotten workout is met since Ember started, so it opens by itself once
     * and does not come back each time the owner looks away from it.
     */
    fun shouldOpenForFinishTime(session: WorkoutSession, now: Long = nowMillis()): Boolean {
        if (session.entries.isEmpty() || !WorkoutTimeCap.isOver(session, now) || openedForFinishTime == session.id) return false
        openedForFinishTime = session.id
        return true
    }

    /**
     * Load the running session into an empty draft, for a workout screen restored after Android
     * ended the app in the background. Never starts a new workout: with none running, [onNone] runs.
     */
    fun reloadActive(onNone: () -> Unit) {
        if (draftState.value != null) return
        viewModelScope.launch {
            val session = repo.getActiveSession() ?: return@launch onNone()
            if (draftState.value != null) return@launch
            draftState.value = session
            doneSetIdsState.value = session.setIdsMarkedDone
        }
    }

    /** "near Brno gym", shown beside the location chip when a fix matched a saved place. */
    private val nearHintState = MutableStateFlow<String?>(null)
    val nearHint: StateFlow<String?> = nearHintState.asStateFlow()

    /** A gym or Home with no position yet, offered once: "Save this spot as <place>?". */
    private val positionOfferState = MutableStateFlow<PositionOffer?>(null)
    val positionOffer: StateFlow<PositionOffer?> = positionOfferState.asStateFlow()

    private var locationPickedByHand = false
    private var suggestionJob: Job? = null

    /**
     * One coarse fix after a new workout starts. The workout is already running at the last used
     * location, so this never waits on anything: a match switches the chip to that place unless the
     * owner picked one first, and no fix, no permission or no match changes nothing.
     */
    private fun suggestLocation() {
        locationPickedByHand = false
        nearHintState.value = null
        positionOfferState.value = null
        suggestionJob?.cancel()
        suggestionJob = viewModelScope.launch {
            val locations = repo.getLocations()
            val result = suggester.suggest(locations) ?: return@launch
            val session = draftState.value ?: return@launch
            result.near?.let { near ->
                if (!locationPickedByHand) nearHintState.value = near.name
                startLocationSwitch(session.locationId, locationPickedByHand, near)?.let { id ->
                    mutate { it.copy(locationId = id) }
                }
            }
            val answered = prefs?.positionOfferAnswered?.first().orEmpty()
            val place = locations.firstOrNull { it.id == (draftState.value?.locationId) }
            if (!locationPickedByHand) {
                positionOfferFor(place, result.near, answered)?.let { positionOfferState.value = PositionOffer(it, result.fix) }
            }
        }
    }

    /** Save the fix from workout start as the position of the offered place. */
    fun acceptPositionOffer() {
        val offer = positionOfferState.value ?: return
        positionOfferState.value = null
        viewModelScope.launch {
            // Read it again so a rename or archive made since the workout started is kept.
            val place = repo.getLocation(offer.location.id) ?: return@launch
            repo.saveLocation(place.copy(latitude = offer.fix.latitude, longitude = offer.fix.longitude))
            prefs?.markPositionOfferAnswered(offer.location.id)
            nearHintState.value = place.name
        }
    }

    fun dismissPositionOffer() {
        val offer = positionOfferState.value ?: return
        positionOfferState.value = null
        viewModelScope.launch { prefs?.markPositionOfferAnswered(offer.location.id) }
    }

    fun loadActiveIfAny() {
        if (draftState.value != null) return
        viewModelScope.launch {
            repo.getActiveSession()?.let {
                draftState.value = it
                doneSetIdsState.value = it.setIdsMarkedDone
            }
        }
    }

    // A resumed workout (after backgrounding or process death) shows the same checkmarks, because
    // completion is stored on each set as performedAtUtc.

    /** Flush the working draft to the repository — called when the live screen is left/backgrounded. */
    fun flush() = persist()

    // --- Structural edits ----------------------------------------------------------------------

    fun rename(name: String) = mutate(persist = false) { it.copy(name = name) }

    /** Moves the live workout to another location (null is "Unknown location"). */
    fun setLocation(locationId: String?) {
        locationPickedByHand = true
        nearHintState.value = null
        positionOfferState.value = null
        mutate { it.copy(locationId = locationId) }
    }

    // --- Notes (saved right away; each comes from an explicit Save in the note sheet) ----------

    fun setWorkoutNote(text: String) = mutate { it.copy(notes = text.trim()) }

    fun setEntryNote(entryId: String, text: String) =
        mutate { it.withEntry(entryId) { entry -> entry.copy(notes = text.trim()) } }

    fun setSetNote(entryId: String, setId: String, text: String) =
        mutate { it.withSet(entryId, setId) { set -> set.copy(notes = text.trim()) } }

    /** Adds [exercise] at the end, starting from the suggested or last time's sets when there are any. */
    fun addExercise(exercise: Exercise) = addExercises(listOf(exercise), asSuperset = false)

    /** Adds several exercises at the end in order, grouped as one superset when asked and when there are two or more. */
    fun addExercises(exercises: List<Exercise>, asSuperset: Boolean) {
        if (exercises.isEmpty()) return
        viewModelScope.launch {
            val start = draftState.value?.entries?.size ?: 0
            val added = exercises.mapIndexed { i, exercise ->
                val base = repo.newEntryForExercise(exercise, sortOrder = start + i)
                val prefill = history.prefill(exercise, draftState.value?.locationId)
                prefill?.rationale?.let { suggestionState.value = it }
                prefill?.let { base.copy(strengthSets = it.sets) } ?: base
            }
            mutate { it.withEntriesAdded(added, asSuperset) }
        }
    }

    /** The empty workout's shortcuts: start over from a past workout's sets, or from a template. */
    fun repeatWorkout(past: WorkoutSession) = mutate { it.repeating(past) }
    fun switchToTemplate(template: WorkoutTemplate) = mutate { it.switchedTo(template) }

    /** Saves a new exercise from the quick form to the library and adds it to the workout. */
    fun createAndAdd(exercise: Exercise) {
        viewModelScope.launch { addExercise(repo.saveExercise(exercise)) }
    }

    /** Swaps an exercise for another (the machine is taken) and keeps its logged sets. */
    fun replaceExercise(entryId: String, exercise: Exercise) =
        mutate { it.withEntry(entryId) { entry -> entry.replacedWith(exercise) } }

    fun removeEntry(entryId: String) = mutate { session ->
        session.copy(entries = normalizeSupersetGroups(session.entries.filterNot { it.id == entryId }))
    }

    fun moveEntry(entryId: String, up: Boolean) = mutate { session ->
        val moved = session.withEntryMoved(entryId, up)
        moved.copy(entries = normalizeSupersetGroups(moved.entries))
    }

    /** Join/ungroup this exercise with the previous consecutive entry. */
    fun toggleSupersetWithPrevious(entryId: String) = mutate { session ->
        session.copy(entries = toggleSupersetBoundary(session.entries, entryId))
    }

    fun ungroupSuperset(groupId: Int) = mutate { session ->
        session.copy(entries = clearSupersetGroup(session.entries, groupId))
    }

    fun removeFromSuperset(entryId: String) = mutate { session ->
        session.copy(entries = removeFromSupersetGroup(session.entries, entryId))
    }

    fun extendSuperset(groupId: Int, before: Boolean) = mutate { session ->
        session.copy(entries = extendSupersetGroup(session.entries, groupId, before))
    }

    fun toggleEntryWeightUnit(entryId: String, fallback: com.lukr99.workout.settings.UnitSystem) = mutate {
        it.withEntry(entryId) { entry ->
            entry.withWeightUnitToggled(poundsByDefault = fallback == com.lukr99.workout.settings.UnitSystem.Imperial)
        }
    }

    fun startEntry(entryId: String) = mutate { it.withEntryStarted(entryId, nowMillis()) }

    fun finishEntry(entryId: String) = mutate { it.withEntryFinished(entryId, nowMillis()) }

    fun reopenEntry(entryId: String) = mutate { it.withEntry(entryId) { entry -> entry.copy(completedAtUtc = null) } }

    fun addSet(entryId: String) = mutate { it.withEntry(entryId, WorkoutEntry::withSetAdded) }
    fun duplicateSet(entryId: String, setId: String) = mutate { it.withEntry(entryId) { e -> e.withSetDuplicated(setId) } }

    fun removeSet(entryId: String, setId: String) = mutate {
        it.withEntry(entryId) { entry -> entry.copy(strengthSets = entry.strengthSets.filterNot { set -> set.id == setId }) }
    }

    // --- Set field edits (in-memory only; flushed on done/finish) -------------------------------

    fun updateSet(entryId: String, setId: String, transform: (StrengthSet) -> StrengthSet) =
        mutate(persist = false) { it.withSet(entryId, setId, transform) }

    fun setReps(entryId: String, setId: String, reps: Int) =
        updateSet(entryId, setId) { it.copy(reps = reps.coerceAtLeast(0)) }

    fun setWeight(entryId: String, setId: String, weightKg: Double) =
        updateSet(entryId, setId) { it.copy(weightKg = weightKg.coerceAtLeast(0.0)) }

    fun setRepsInReserve(entryId: String, setId: String, reps: Int?) =
        updateSet(entryId, setId) { it.withRepsInReserve(reps) }

    /** Edit a cardio entry's duration/distance/calories in the live draft (persisted on finish). */
    fun updateCardio(entryId: String, transform: (com.lukr99.workout.domain.CardioEntryData) -> com.lukr99.workout.domain.CardioEntryData) =
        mutate(persist = false) {
            it.withEntry(entryId) { entry ->
                entry.copy(cardioData = transform(entry.cardioData ?: com.lukr99.workout.domain.CardioEntryData(workoutEntryId = entry.id)))
            }
        }

    /** Toggle one tag without disturbing the others; the legacy single type stays export-friendly. */
    fun toggleSetTag(entryId: String, setId: String, tag: SetTag) =
        mutate { it.withSet(entryId, setId) { set -> set.withTagToggled(tag) } }

    /** Mark/unmark a set done. Both directions persist the draft; marking done starts the rest timer. */
    fun toggleSetDone(entryId: String, setId: String) {
        val currentlyDone = setId in doneSetIdsState.value
        doneSetIdsState.update { if (currentlyDone) it - setId else it + setId }
        // Stamp completion onto the set itself so the checkmark (and the typed reps/weight) survive
        // leaving the screen or the OS reclaiming the process — doneSetIds alone is in-memory only.
        val stamp = if (currentlyDone) null else nowMillis()
        mutate(persist = false) { it.withSetDone(entryId, setId, stamp) }
        if (!currentlyDone) {
            val entry = draftState.value?.entries?.firstOrNull { it.id == entryId }
            val restSecs = entry?.let { restSecondsFor(it) } ?: defaultRest
            startRest(restSecs)
            evaluatePr(entryId, setId)
            evaluateSplit(entryId)
        }
        persist()
    }

    /** After a set is done, maybe ask whether this exercise should be tracked per gym. */
    private fun evaluateSplit(entryId: String) {
        val draft = draftState.value ?: return
        if (splitPromptState.value != null) return
        viewModelScope.launch { splitPrompts.check(draft, entryId)?.let { splitPromptState.value = it } }
    }

    /** "Track per gym": from now on this exercise only reads workouts at the workout's location. */
    fun acceptSplit() {
        val prompt = splitPromptState.value ?: return
        splitPromptState.value = null
        viewModelScope.launch {
            repo.setTrackPerLocation(prompt.exerciseId, true)
            historyVersion.update { it + 1 }
        }
    }

    /** "Not now" asks again in a later workout; [never] is "Don't ask again" for this exercise. */
    fun dismissSplit(never: Boolean) {
        val prompt = splitPromptState.value ?: return
        splitPromptState.value = null
        if (never) viewModelScope.launch { repo.muteSplitPrompt(prompt.exerciseId) }
    }

    /**
     * On set-done, ask Phase 3.5 `insights.evaluateSetRecord` whether the entered set beats a stored
     * record. If so, flag the set as a PR (persisted, so it shows the PR badge everywhere) and emit a
     * [PrEvent] the screen turns into the count-up + glow + haptic.
     */
    private fun evaluatePr(entryId: String, setId: String) {
        val entry = draftState.value?.entries?.firstOrNull { it.id == entryId } ?: return
        val set = entry.strengthSets.firstOrNull { it.id == setId } ?: return
        if (entry.exerciseId.isBlank() || set.isWarmup || SetTag.Warmup in set.effectiveTags) return
        if (set.reps <= 0) return
        val locationId = draftState.value?.locationId
        val done = doneSetIdsState.value
        val earlierSets = draftState.value?.entries.orEmpty()
            .filter { it.exerciseId == entry.exerciseId }
            .flatMap { it.strengthSets }
            .filter { it.id != setId && it.id in done }
        viewModelScope.launch {
            val scope = repo.locationScope(entry.exerciseId, locationId)
            val achievement = insights.evaluateSetRecord(entry.exerciseId, set, scope = scope, earlierSets = earlierSets)
            if (!achievement.isPersonalRecord) return@launch
            // Flag the set as a PR in the draft (persist so history keeps the badge).
            mutate { it.withSet(entryId, setId) { s -> s.copy(isPr = true) } }
            prEventState.value = PrEvent(
                id = ++prEventSequence,
                exerciseName = entry.exerciseSnapshotName,
                estimated1RmKg = Estimates.epley(set.weightKg, set.reps),
                headline = achievement.headline,
                bodyweightReps = set.reps.takeIf { set.weightKg <= 0.0 },
            )
        }
    }

    // --- Rest timer ----------------------------------------------------------------------------
    fun startRest(seconds: Int) = restTimer.start(seconds)
    fun addRest(seconds: Int) = restTimer.add(seconds)
    fun skipRest() = restTimer.skip()

    // --- Finish / discard ----------------------------------------------------------------------

    /**
     * Saves the workout as finished, unticked sets counted or left out, then runs [afterSave] (the
     * template update, if any). A non-blank [name] replaces the workout's name. [finishedAt] is the
     * finish picked for a forgotten workout; without one it ends now. Either way it lasts a day at most.
     */
    fun finish(countUnticked: Boolean, name: String? = null, finishedAt: Long? = null, afterSave: suspend (WorkoutSession) -> Unit = {}, onDone: () -> Unit) {
        val session = draftState.value ?: return onDone()
        if (finalizing) return
        finalizing = true
        viewModelScope.launch {
            try {
                persistJob?.cancelAndJoin()
                val counted = nowMillis().let { now -> WorkoutTimeCap.allowedFinish(session, finishedAt ?: now, now) }
                    .let { session.withUntickedSets(countUnticked, it).completedAt(it) }
                    .let { if (name.isNullOrBlank()) it else it.copy(name = name.trim()) }
                // Count the PR marks again, so a set edited or unticked after its banner keeps no stale mark.
                val prIds = runCatching { insights.prSetIds(counted) { repo.locationScope(it, counted.locationId) } }.getOrNull()
                val marked = if (prIds == null) counted else counted.copy(
                    entries = counted.entries.map { e -> e.copy(strengthSets = e.strengthSets.map { it.copy(isPr = it.id in prIds) }) },
                )
                val saved = persistMutex.withLock { repo.saveWorkoutSession(marked) }
                runCatching { afterSave(saved) }
                clear()
                onDone()
            } finally {
                finalizing = false
            }
        }
    }

    fun discard(onDone: () -> Unit) {
        val session = draftState.value ?: return onDone()
        if (finalizing) return
        finalizing = true
        viewModelScope.launch {
            try {
                persistJob?.cancelAndJoin()
                persistMutex.withLock {
                    repo.saveWorkoutSession(
                        session.copy(
                            status = WorkoutSessionStatus.Discarded,
                            endedAtUtc = nowMillis(),
                        ),
                    )
                }
                clear()
                onDone()
            } finally {
                finalizing = false
            }
        }
    }

    // --- Helpers -------------------------------------------------------------------------------
    fun estimatedVolumeKg(): Double = // ticked sets only, matching the set count beside it
        draftState.value?.entries?.sumOf { e -> Estimates.volume(e.strengthSets.filter { it.performedAtUtc != null }) } ?: 0.0

    private fun restSecondsFor(entry: WorkoutEntry): Int {
        val fromCatalog = exercises.value.firstOrNull { it.id == entry.exerciseId }?.defaultRestSeconds
        return fromCatalog ?: defaultRest
    }

    private fun clear() {
        draftState.value = null
        doneSetIdsState.value = emptySet()
        splitPromptState.value = null
        splitPrompts.reset()
        suggestionJob?.cancel()
        nearHintState.value = null
        positionOfferState.value = null
        skipRest()
    }

    private inline fun mutate(persist: Boolean = true, crossinline transform: (WorkoutSession) -> WorkoutSession) {
        val current = draftState.value ?: return
        val updated = transform(current)
        draftState.value = updated
        if (persist) persist()
    }

    /**
     * Cancel-and-replace flush of the working draft. Only one repository write can run at a time,
     * and a newer snapshot supersedes a stale save that is queued or in flight. Ids are assigned
     * client-side and the repository preserves non-blank ids, so we deliberately do NOT read the
     * result back; that would clobber reps/weight typed while the save was in flight.
     */
    private fun persist() {
        if (finalizing) return
        val session = draftState.value ?: return
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            persistMutex.withLock { repo.saveWorkoutSession(session) }
        }
    }

    private data class OnScreen(val sessionId: String, val exerciseIds: Set<String>, val locationId: String?, val version: Int)

    companion object {
        fun factory(
            repo: WorkoutRepository,
            settings: com.lukr99.workout.settings.SettingsStore,
            insights: WorkoutInsightsService,
            suggester: PlaceSuggester,
            prefs: DevicePrefs,
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { LiveWorkoutViewModel(repo, settings, insights, suggester, prefs) }
            }
    }
}
