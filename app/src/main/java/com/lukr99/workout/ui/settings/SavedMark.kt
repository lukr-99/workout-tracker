package com.lukr99.workout.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.lukr99.workout.ui.components.rememberReduceMotion
import com.lukr99.workout.ui.i18n.SettingsText
import com.lukr99.workout.ui.theme.EmberTheme
import kotlinx.coroutines.delay

private const val IN_MS = 120
private const val HOLD_MS = 1_500
private const val OUT_MS = 250

/**
 * "Saved" beside a control after a change, since Settings has no Save button. [saves] counts the
 * changes; each new one shows the mark again. Screen readers hear it politely.
 */
@Composable
internal fun SavedMark(saves: Int) {
    val reduceMotion = rememberReduceMotion()
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(saves) {
        if (saves == 0) return@LaunchedEffect
        visible = true
        delay((IN_MS + HOLD_MS).toLong())
        visible = false
    }
    AnimatedVisibility(
        visible,
        enter = fadeIn(tween(if (reduceMotion) 0 else IN_MS)),
        exit = fadeOut(tween(if (reduceMotion) 0 else OUT_MS)),
    ) {
        Text(
            SettingsText.saved.text(),
            style = MaterialTheme.typography.labelMedium,
            color = EmberTheme.colors.success,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}
