package com.lukr99.workout.ui.screens

import com.lukr99.workout.domain.nowMillis
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import com.lukr99.workout.domain.BodyParts
import com.lukr99.workout.domain.Exercise
import com.lukr99.workout.domain.Location
import com.lukr99.workout.domain.nameOf
import com.lukr99.workout.domain.StrengthSet
import com.lukr99.workout.domain.WorkoutSession
import com.lukr99.workout.domain.WorkoutTemplate
import com.lukr99.workout.settings.UnitSystem
import com.lukr99.workout.ui.LiveWorkoutViewModel
import com.lukr99.workout.ui.TemplateChoice
import com.lukr99.workout.ui.components.ConfirmDialog
import com.lukr99.workout.ui.components.ExerciseGuideSheet
import com.lukr99.workout.ui.components.ExercisePickerScreen
import com.lukr99.workout.ui.components.Format
import com.lukr99.workout.ui.components.NoteEditorSheet
import com.lukr99.workout.ui.components.QuickCreateSheet
import com.lukr99.workout.ui.components.SetOptionsSheet
import com.lukr99.workout.ui.i18n.LiveWorkoutText
import com.lukr99.workout.ui.i18n.LiveSheetsText
import com.lukr99.workout.ui.i18n.LocalLanguage

/** Shows the one sheet or dialog [sheet] names over the live workout. [onSheet] opens another or closes it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LiveWorkoutSheets(
    sheet: LiveSheet?,
    session: WorkoutSession?,
    vm: LiveWorkoutViewModel,
    units: UnitSystem,
    exercises: List<Exercise>,
    catalog: Map<String, Exercise>,
    locations: List<Location>,
    locationNotes: Map<String, String>,
    onSheet: (LiveSheet?) -> Unit,
    onEditExercise: (String) -> Unit,
    onOpenHistory: (String) -> Unit,
    onWorkoutSaved: suspend (WorkoutSession) -> Unit,
    onClose: () -> Unit,
    toast: (String) -> Unit,
) {
    val close = { onSheet(null) }
    val lang = LocalLanguage.current
    val entries = session?.entries.orEmpty()
    when (sheet) {
        null -> Unit
        LiveSheet.AddExercise -> {
            val recentIds by produceState(emptyList<String>()) { value = vm.history.recentExerciseIds() }
            val lastSets by produceState(emptyMap<String, List<StrengthSet>>(), recentIds) { value = vm.history.lastSets(recentIds.toSet(), session?.locationId) }
            ExercisePickerScreen(
                exercises = exercises,
                onDismiss = close,
                onPick = {},
                title = LiveWorkoutText.addExercises.get(lang),
                subtitle = LiveSheetsText.pickerSubtitle.get(lang),
                recentIds = recentIds,
                hint = { ex -> lastSets[ex.id]?.maxByOrNull { it.weightKg }?.let { LiveSheetsText.lastWeightReps.get(lang, "weight" to Format.weight(it.weightKg, units), "reps" to it.reps) } },
                onCreate = { onSheet(LiveSheet.QuickCreate(it)) },
                onPickMany = { picked, asSuperset ->
                    vm.addExercises(picked, asSuperset)
                    close()
                    toast(
                        if (picked.size == 1) {
                            LiveSheetsText.oneExerciseAdded.get(lang, "name" to picked.single().name)
                        } else {
                            LiveSheetsText.exercisesAdded.get(lang, picked.size)
                        },
                    )
                },
            )
        }
        is LiveSheet.QuickCreate -> QuickCreateSheet(
            initialName = sheet.name,
            bodyParts = BodyParts.options(catalog.values.toList()).take(BodyParts.common.size),
            onCreate = {
                vm.createAndAdd(it)
                close()
                toast(LiveSheetsText.createdAndAdded.get(lang, "name" to it.name))
            },
            onDismiss = { onSheet(LiveSheet.AddExercise) },
        )
        is LiveSheet.Replace -> {
            val entry = entries.firstOrNull { it.id == sheet.entryId } ?: return close()
            val sameKind = exercises.filter { it.category == entry.entryType && it.id != entry.exerciseId }
            ExercisePickerScreen(sameKind, onDismiss = close, title = LiveSheetsText.replaceTitle.get(lang, "name" to entry.exerciseSnapshotName), onPick = {
                vm.replaceExercise(entry.id, it)
                close()
                toast(LiveSheetsText.swappedFor.get(lang, "name" to it.name))
            })
        }
        is LiveSheet.Menu -> {
            val index = entries.indexOfFirst { it.id == sheet.entryId }
            val entry = entries.getOrNull(index) ?: return close()
            val catalogExercise = catalog[entry.exerciseId]
            ExerciseMenuSheet(
                entry = entry,
                units = units,
                options = ExerciseMenuOptions(
                    inSuperset = entry.supersetGroup != null,
                    nextName = entries.getOrNull(index + 1)?.exerciseSnapshotName,
                    previousName = entries.getOrNull(index - 1)?.exerciseSnapshotName,
                    canMoveUp = index > 0,
                    canMoveDown = index < entries.lastIndex,
                    hasGuide = catalogExercise != null,
                ),
                loadOutings = { vm.history.outings(entry.exerciseId, vm.draft.value?.locationId) },
                onReplace = { onSheet(LiveSheet.Replace(entry.id)) },
                onSuperset = {
                    val next = entries.getOrNull(index + 1)
                    when {
                        entry.supersetGroup != null -> vm.removeFromSuperset(entry.id)
                        next != null -> vm.toggleSupersetWithPrevious(next.id)
                        else -> vm.toggleSupersetWithPrevious(entry.id)
                    }
                },
                onFullHistory = entry.exerciseId.takeIf { it.isNotBlank() }?.let { id -> { onOpenHistory(id) } },
                onMoveUp = { vm.moveEntry(entry.id, up = true) },
                onMoveDown = { vm.moveEntry(entry.id, up = false) },
                onEditNote = { onSheet(LiveSheet.Note(NoteTarget.Entry(entry.id))) },
                onEditLocationNote = session?.locationId?.let { { onSheet(LiveSheet.LocationNote(entry.id)) } },
                locationName = locations.nameOf(session?.locationId),
                hasLocationNote = locationNotes[entry.exerciseId].orEmpty().isNotBlank(),
                onShowGuide = { catalogExercise?.let { onSheet(LiveSheet.Guide(it)) } },
                onRemove = { vm.removeEntry(entry.id) },
                onDismiss = close,
            )
        }
        is LiveSheet.SetOptions -> {
            val set = entries.firstOrNull { it.id == sheet.entryId }?.strengthSets?.firstOrNull { it.id == sheet.setId }
                ?: return close()
            SetOptionsSheet(
                set = set,
                onToggleTag = { vm.toggleSetTag(sheet.entryId, sheet.setId, it) },
                onRepsInReserve = { vm.setRepsInReserve(sheet.entryId, sheet.setId, it) },
                onEditNote = { onSheet(LiveSheet.Note(NoteTarget.Set(sheet.entryId, sheet.setId))) },
                onDuplicate = { vm.duplicateSet(sheet.entryId, sheet.setId) },
                onRemove = { vm.removeSet(sheet.entryId, sheet.setId) },
                onDismiss = close,
            )
        }
        is LiveSheet.Note -> {
            if (session == null) return close()
            NoteTargetSheet(
                target = sheet.target,
                session = session,
                onSaveWorkout = vm::setWorkoutNote,
                onSaveEntry = vm::setEntryNote,
                onSaveSet = vm::setSetNote,
                onDismiss = close,
            )
        }
        is LiveSheet.LocationNote -> {
            val entry = entries.firstOrNull { it.id == sheet.entryId } ?: return close()
            // Pinned to the gym the sheet opened for, so a location change (like a GPS switch) cannot move the note.
            val locationId = remember(sheet) { session?.locationId } ?: return close()
            if (session?.locationId != locationId) return close()
            NoteEditorSheet(
                title = LiveSheetsText.gymNoteTitle.get(lang, "name" to entry.exerciseSnapshotName),
                initial = locationNotes[entry.exerciseId].orEmpty(),
                hint = LiveSheetsText.gymNoteSheetHint.get(lang, "place" to locations.nameOf(session?.locationId)),
                placeholder = LiveSheetsText.gymNotePlaceholder.get(lang),
                onSave = { vm.setLocationNote(entry.exerciseId, locationId, it) },
                onDismiss = close,
            )
        }
        is LiveSheet.Guide -> ExerciseGuideSheet(
            exercise = sheet.exercise,
            onEdit = { onEditExercise(sheet.exercise.id) },
            onDismiss = close,
        )
        is LiveSheet.Superset -> SupersetEditorSheet(
            groupId = sheet.groupId,
            entries = entries,
            onAddBefore = { vm.extendSuperset(sheet.groupId, before = true); close() },
            onAddAfter = { vm.extendSuperset(sheet.groupId, before = false); close() },
            onRemoveEntry = { vm.removeFromSuperset(it); close() },
            onUngroup = { vm.ungroupSuperset(sheet.groupId); close() },
            onDismiss = close,
        )
        LiveSheet.ConfirmFinish -> {
            if (session == null) return close()
            val template by produceState<WorkoutTemplate?>(null, session.templateId) { value = vm.templates.templateOf(session) }
            FinishWorkoutSheet(
                session = session,
                template = template,
                units = units,
                nowUtcMillis = nowMillis(),
                onFinish = { choice, name, countUnticked, workoutName, finishedAt ->
                    val from = template
                    vm.finish(countUnticked, workoutName, finishedAt, afterSave = { saved ->
                        if (from != null) vm.templates.apply(saved, from, choice, name)
                        onWorkoutSaved(saved)
                    }) {
                        onClose()
                        toast(
                            when {
                                from == null || choice == TemplateChoice.Keep -> LiveSheetsText.workoutSaved.get(lang)
                                choice == TemplateChoice.Update -> LiveSheetsText.workoutSavedUpdated.get(lang, "name" to from.name)
                                else -> LiveSheetsText.workoutSavedNewTemplate.get(lang)
                            },
                        )
                    }
                },
                onDismiss = close,
            )
        }
        LiveSheet.ConfirmDiscard -> ConfirmDialog(
            title = LiveSheetsText.discardTitle.get(lang),
            message = LiveSheetsText.discardMessage.get(lang),
            confirmLabel = LiveSheetsText.discardConfirm.get(lang),
            destructive = true,
            onConfirm = { vm.discard { onClose() } },
            onDismiss = close,
        )
    }
}
