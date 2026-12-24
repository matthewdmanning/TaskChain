package com.taskchain.features.authoring.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.cyberpunkandroid.components.CyberButton
import com.example.cyberpunkandroid.components.CyberButtonSize
import com.example.cyberpunkandroid.components.CyberButtonStyle
import com.example.cyberpunkandroid.components.CyberTextField
import com.example.cyberpunkandroid.icons.CyberIcon
import com.example.cyberpunkandroid.icons.CyberIcons
import com.taskchain.R
import com.taskchain.core.designsystem.TaskChainDesignSystem
import com.taskchain.core.model.RoutineSubtask
import com.taskchain.core.model.RoutineSubtaskId
import com.taskchain.core.ui.bringIntoViewOnFocus
import com.taskchain.core.ui.shouldStackAdaptiveRow
import kotlin.math.absoluteValue

/**
 * Renders editable subtask fields with smooth drag-reordering, adaptive field reflow, and accessible list controls.
 * Inputs: `subtasks` — ordered subtask values; `durationText` — raw duration text for each subtask; callbacks — plain subtask IDs and
 * field values for the owning ViewModel; `durationErrorIds` — subtasks whose raw duration is invalid;
 * `showTitleErrors` — true after a save attempt found a blank subtask title.
 * Dependencies: `CyberTextField`, `CyberButton`, `TaskChainDesignSystem` tokens, `bringIntoViewOnFocus`, and the caller's state holder.
 */
@Composable
fun BuilderSubtaskEditor(
    subtasks: List<RoutineSubtask>,
    durationText: (RoutineSubtask) -> String = { it.durationSeconds.toString() },
    durationErrorIds: Set<RoutineSubtaskId> = emptySet(),
    showTitleErrors: Boolean = false,
    onTitleChange: (RoutineSubtaskId, String) -> Unit,
    onDurationChange: (RoutineSubtaskId, String) -> Unit,
    onAddSubtask: () -> Unit,
    onRemoveSubtask: (RoutineSubtaskId) -> Unit,
    onMoveSubtask: (RoutineSubtaskId, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = TaskChainDesignSystem.spacing()
    val fontScale = LocalDensity.current.fontScale
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        subtasks.forEachIndexed { index, subtask ->
            key(subtask.id.value) {
                var dragOffset by remember(subtask.id) { mutableStateOf(0f) }
                var isDragging by remember(subtask.id) { mutableStateOf(false) }
                var rowHeightPx by remember(subtask.id) { mutableIntStateOf(0) }
                var previousIndex by remember(subtask.id) { mutableIntStateOf(index) }
                val placementOffset = remember(subtask.id) { Animatable(0f) }
                val gapPx = with(LocalDensity.current) { spacing.small.toPx() }
                // Slide non-dragged siblings from their previous slot to their new slot when reordered.
                LaunchedEffect(index) {
                    val deltaSlots = previousIndex - index
                    previousIndex = index
                    if (deltaSlots != 0 && !isDragging && rowHeightPx > 0) {
                        placementOffset.snapTo(deltaSlots * (rowHeightPx + gapPx))
                        placementOffset.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(SUBTASK_DRAG_TRANSITION_MILLIS, easing = FastOutSlowInEasing),
                        )
                    }
                }
                val dragScale by animateFloatAsState(
                    targetValue = if (isDragging) SUBTASK_DRAG_SCALE else 1f,
                    animationSpec = tween(SUBTASK_DRAG_TRANSITION_MILLIS, easing = FastOutSlowInEasing),
                    label = "SubtaskDragScale",
                )
                val dragElevation by animateDpAsState(
                    targetValue = if (isDragging) spacing.small else 0.dp,
                    animationSpec = tween(SUBTASK_DRAG_TRANSITION_MILLIS, easing = FastOutSlowInEasing),
                    label = "SubtaskDragElevation",
                )
                val titleError = stringResource(R.string.subtask_title_required)
                    .takeIf { showTitleErrors && subtask.title.isBlank() }
                val durationError = stringResource(R.string.subtask_duration_invalid)
                    .takeIf { subtask.id in durationErrorIds }
                val hasError = titleError != null || durationError != null
                val moveUp = stringResource(R.string.subtask_move_up)
                val moveDown = stringResource(R.string.subtask_move_down)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { rowHeightPx = it.height }
                        .zIndex(if (isDragging) 10f else 0f)
                        .graphicsLayer {
                            translationY = dragOffset + placementOffset.value
                            scaleX = dragScale
                            scaleY = dragScale
                            shadowElevation = dragElevation.toPx()
                        }
                        .clip(TaskChainDesignSystem.Shapes.compactPanel)
                        .background(TaskChainDesignSystem.Colors.surface)
                        .border(
                            TaskChainDesignSystem.Strokes.hairline,
                            when {
                                isDragging -> TaskChainDesignSystem.Colors.primary
                                hasError -> TaskChainDesignSystem.Colors.danger
                                else -> TaskChainDesignSystem.Colors.border
                            },
                            TaskChainDesignSystem.Shapes.compactPanel,
                        )
                        .padding(TaskChainDesignSystem.Space.small)
                        .semantics {
                            customActions = buildList {
                                if (index > 0) add(CustomAccessibilityAction(moveUp) { onMoveSubtask(subtask.id, -1); true })
                                if (index < subtasks.lastIndex) add(CustomAccessibilityAction(moveDown) { onMoveSubtask(subtask.id, 1); true })
                            }
                        },
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                    verticalAlignment = Alignment.Top,
                ) {
                    CyberIcon(
                        iconRes = CyberIcons.Drag,
                        contentDescription = stringResource(R.string.subtask_drag_handle),
                        tint = if (isDragging) TaskChainDesignSystem.Colors.primary else TaskChainDesignSystem.Colors.textSecondary,
                        size = TaskChainDesignSystem.Sizes.iconLarge,
                        modifier = Modifier
                            .widthIn(min = TaskChainDesignSystem.Sizes.touchTarget)
                            .heightIn(min = TaskChainDesignSystem.Sizes.touchTarget)
                            .pointerInput(subtask.id.value) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { isDragging = true },
                                    onDragEnd = { dragOffset = 0f; isDragging = false },
                                    onDragCancel = { dragOffset = 0f; isDragging = false },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragOffset += amount.y
                                        if (dragOffset.absoluteValue >= TaskChainDesignSystem.reorderDragDistance.toPx()) {
                                            onMoveSubtask(subtask.id, if (dragOffset > 0) 1 else -1)
                                            dragOffset = 0f
                                        }
                                    },
                                )
                            },
                    )
                    BoxWithConstraints(modifier = Modifier.weight(1f)) {
                        val stackControls = shouldStackAdaptiveRow(
                            maxWidth = maxWidth,
                            fontScale = fontScale,
                            minWideWidth = SUBTASK_INLINE_CONTROLS_MIN_WIDTH,
                        )
                        val durationField: @Composable (Modifier) -> Unit = { fieldModifier ->
                            Column(modifier = fieldModifier) {
                                CyberTextField(
                                    value = durationText(subtask),
                                    placeholder = stringResource(R.string.subtask_duration_seconds),
                                    isError = durationError != null,
                                    modifier = Modifier.fillMaxWidth().bringIntoViewOnFocus().fieldError(durationError),
                                    onValueChange = { onDurationChange(subtask.id, it) },
                                )
                                durationError?.let { BuilderErrorText(it) }
                            }
                        }
                        val removeButton: @Composable (Modifier) -> Unit = { buttonModifier ->
                            CyberButton(
                                modifier = buttonModifier.heightIn(min = TaskChainDesignSystem.Sizes.touchTarget),
                                onClick = { onRemoveSubtask(subtask.id) },
                                style = CyberButtonStyle.Outline,
                                size = CyberButtonSize.Small,
                            ) {
                                Text(stringResource(R.string.subtask_remove))
                            }
                        }
                        Column(modifier = Modifier.fillMaxWidth()) {
                            CyberTextField(
                                value = subtask.title,
                                placeholder = stringResource(R.string.subtask_title),
                                isError = titleError != null,
                                modifier = Modifier.fillMaxWidth().bringIntoViewOnFocus().fieldError(titleError),
                                onValueChange = { onTitleChange(subtask.id, it) },
                            )
                            titleError?.let { BuilderErrorText(it) }
                            Spacer(Modifier.height(spacing.small))
                            if (stackControls) {
                                durationField(Modifier.fillMaxWidth())
                                Spacer(Modifier.height(spacing.small))
                                removeButton(Modifier.fillMaxWidth())
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    durationField(Modifier.weight(1f))
                                    removeButton(Modifier)
                                }
                            }
                        }
                    }
                }
            }
        }
        CyberButton(
            modifier = Modifier.fillMaxWidth().heightIn(min = TaskChainDesignSystem.Sizes.touchTarget),
            onClick = onAddSubtask,
            style = CyberButtonStyle.Outline,
            size = CyberButtonSize.Large,
        ) {
            Text(stringResource(R.string.subtask_add))
        }
    }
}

private const val SUBTASK_DRAG_TRANSITION_MILLIS = 250
private const val SUBTASK_DRAG_SCALE = 1.03f
private val SUBTASK_INLINE_CONTROLS_MIN_WIDTH = 280.dp

/** Use this function to show one builder error that screen readers announce when it appears. */
@Composable
internal fun BuilderErrorText(text: String) {
    Text(
        text = text,
        color = TaskChainDesignSystem.Colors.danger,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** Use this function to give a field the error that screen readers read with it; null means no error. */
internal fun Modifier.fieldError(message: String?): Modifier =
    if (message == null) this else semantics { error(message) }
