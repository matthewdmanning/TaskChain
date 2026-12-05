package com.taskchain.features.authoring.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cyberpunkandroid.components.CyberBadge
import com.example.cyberpunkandroid.components.CyberBadgeVariant
import com.example.cyberpunkandroid.components.CyberButtonSize
import com.example.cyberpunkandroid.components.CyberButtonStyle
import com.example.cyberpunkandroid.components.CyberCard
import com.example.cyberpunkandroid.components.CyberModal
import com.example.cyberpunkandroid.components.GlowingText
import com.taskchain.R
import com.taskchain.core.designsystem.CyberButton
import com.taskchain.core.designsystem.TaskChainDesignSystem
import com.taskchain.core.designsystem.pressAction
import com.taskchain.core.ui.SECONDS_PER_MINUTE
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.launch

internal val DRUM_ITEM_HEIGHT = 56.dp
internal val DRUM_VISIBLE_HEIGHT = 168.dp

/**
 * Task duration trigger and summary inside the routine task accordion.
 * Uses CyberCard and CyberBadge from cyberpunkAndroid, styled through [TaskChainDesignSystem].
 */
@Composable
fun TaskDurationSelector(
    durationSeconds: Long?,
    hasSubtasks: Boolean,
    subtaskCount: Int,
    onOpenPicker: () -> Unit,
    onToggleTimed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val seconds = durationSeconds ?: 0L
    val duration = routineDurationParts(seconds)
    val isTimed = durationSeconds != null && durationSeconds > 0L

    CyberCard(
        modifier = modifier.fillMaxWidth(),
        interactive = false,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = TaskChainDesignSystem.Space.extraSmall),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (hasSubtasks) {
                Text(
                    text = stringResource(
                        R.string.authoring_duration_subtask_summary,
                        duration.first,
                        duration.second,
                        subtaskCount,
                    ),
                    style = TaskChainDesignSystem.TextStyles.display.copy(
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = TaskChainDesignSystem.Colors.textPrimary,
                )
            } else if (isTimed) {
                Text(
                    text = String.format(Locale.ROOT, "%02d:%02d", duration.first, duration.second),
                    style = TaskChainDesignSystem.TextStyles.display.copy(
                        fontSize = 26.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = TaskChainDesignSystem.Colors.primary,
                    modifier = Modifier.clickable(
                        role = Role.Button,
                        onClick = pressAction(onOpenPicker),
                    ),
                )
            } else {
                Text(
                    text = "Manual",
                    style = TaskChainDesignSystem.TextStyles.display.copy(
                        fontSize = 22.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = TaskChainDesignSystem.Colors.textSecondary,
                )
            }

            if (hasSubtasks) {
                CyberBadge(
                    text = "$subtaskCount STEPS",
                    variant = CyberBadgeVariant.Outline,
                )
            } else {
                Box(
                    modifier = Modifier.clickable(
                        role = Role.Button,
                        onClick = pressAction(onToggleTimed),
                    ),
                ) {
                    if (isTimed) {
                        CyberBadge(
                            text = stringResource(R.string.authoring_duration_status_timed),
                            variant = CyberBadgeVariant.Info,
                        )
                    } else {
                        CyberBadge(
                            text = stringResource(R.string.authoring_duration_status_timed),
                            variant = CyberBadgeVariant.Outline,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Themed modal dialog featuring custom cyberpunk-styled 3D cylindrical number pickers for minutes and seconds.
 */
@Composable
fun RoutineDurationPickerDialog(
    initialSeconds: Long?,
    onDismiss: () -> Unit,
    onConfirm: (Long?) -> Unit,
) {
    val spacing = TaskChainDesignSystem.spacing()

    var duration by rememberSaveable(stateSaver = DurationValue.Saver) {
        mutableStateOf(DurationValue.fromSeconds(initialSeconds))
    }

    CyberModal(
        title = stringResource(R.string.authoring_duration),
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.small)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.small),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.authoring_duration_minutes).uppercase(),
                        style = TaskChainDesignSystem.TextStyles.terminalLabel.copy(fontSize = 11.sp, letterSpacing = 1.sp),
                        color = TaskChainDesignSystem.Colors.textSecondary,
                        modifier = Modifier.padding(bottom = TaskChainDesignSystem.Space.extraSmall),
                    )
                    CyberNumberPicker(
                        count = TASK_TIMER_MAX_MINUTES + 1,
                        value = duration.minutes,
                        onValueChange = { newMin ->
                            duration = duration.copy(minutes = newMin, isTimed = true)
                        },
                        wrapAround = false,
                    )
                }

                Text(
                    text = ":",
                    style = TaskChainDesignSystem.TextStyles.display.copy(
                        fontSize = 38.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = TaskChainDesignSystem.Colors.primary,
                    modifier = Modifier.padding(horizontal = TaskChainDesignSystem.Space.medium),
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.authoring_duration_seconds).uppercase(),
                        style = TaskChainDesignSystem.TextStyles.terminalLabel.copy(fontSize = 11.sp, letterSpacing = 1.sp),
                        color = TaskChainDesignSystem.Colors.textSecondary,
                        modifier = Modifier.padding(bottom = TaskChainDesignSystem.Space.extraSmall),
                    )
                    CyberNumberPicker(
                        count = SECONDS_PER_MINUTE.toInt(),
                        value = duration.seconds,
                        onValueChange = { newSec ->
                            duration = duration.copy(seconds = newSec, isTimed = true)
                        },
                        wrapAround = true,
                    )
                }
            }

            Spacer(modifier = Modifier.height(TaskChainDesignSystem.Space.small))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                CyberButton(
                    modifier = Modifier.weight(1f),
                    style = CyberButtonStyle.Ghost,
                    size = CyberButtonSize.Small,
                    onClick = onDismiss,
                ) {
                    Text(stringResource(android.R.string.cancel))
                }

                CyberButton(
                    modifier = Modifier.weight(1f),
                    style = CyberButtonStyle.Primary,
                    size = CyberButtonSize.Small,
                    onClick = {
                        onConfirm(taskTimerFromPicker(duration.minutes, duration.seconds))
                    },
                ) {
                    Text(stringResource(R.string.authoring_duration_apply))
                }
            }
        }
    }
}

/**
 * Custom 3D cylindrical drum number picker with neon slot, snapping, and perspective tilting.
 */
@Composable
internal fun CyberNumberPicker(
    count: Int,
    value: Int,
    onValueChange: (Int) -> Unit,
    wrapAround: Boolean = false,
    modifier: Modifier = Modifier,
    drumWidth: Dp = 116.dp,
    valueFormatter: (Int) -> String = { String.format(Locale.ROOT, "%02d", it) },
) {
    val virtualMultiplier = if (wrapAround) 1000 else 1
    val virtualCount = count * virtualMultiplier
    val initialVirtualIndex = if (wrapAround) (virtualMultiplier / 2) * count + value else value

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialVirtualIndex)
    val density = LocalDensity.current
    val itemHeightPx = with(density) { DRUM_ITEM_HEIGHT.toPx() }
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(value) {
        val currentMod = if (wrapAround) {
            val center = listState.firstVisibleItemIndex
            center % count
        } else {
            listState.firstVisibleItemIndex
        }
        if (!listState.isScrollInProgress && currentMod != value) {
            val target = if (wrapAround) {
                val base = listState.firstVisibleItemIndex - (listState.firstVisibleItemIndex % count)
                base + value
            } else {
                value
            }
            listState.animateScrollToItem(target)
        }
    }

    val currentCenterIndex by remember {
        derivedStateOf {
            val offset = listState.firstVisibleItemScrollOffset
            val index = listState.firstVisibleItemIndex
            val raw = if (offset > itemHeightPx / 2f) index + 1 else index
            if (wrapAround) {
                ((raw % count) + count) % count
            } else {
                raw.coerceIn(0, count - 1)
            }
        }
    }

    LaunchedEffect(currentCenterIndex, listState.isScrollInProgress) {
        if (!listState.isScrollInProgress && currentCenterIndex != value) {
            onValueChange(currentCenterIndex)
        }
    }

    Box(
        modifier = modifier
            .height(DRUM_VISIBLE_HEIGHT)
            .width(drumWidth),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(DRUM_ITEM_HEIGHT)
                .background(
                    TaskChainDesignSystem.Colors.primary.copy(alpha = 0.08f),
                    TaskChainDesignSystem.Shapes.panel,
                )
                .border(
                    TaskChainDesignSystem.Strokes.hairline,
                    TaskChainDesignSystem.Colors.primary.copy(alpha = 0.55f),
                    TaskChainDesignSystem.Shapes.panel,
                ),
        )

        LazyColumn(
            state = listState,
            flingBehavior = snapFlingBehavior,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = DRUM_ITEM_HEIGHT),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(virtualCount) { index ->
                val actualNumber = index % count
                val rawOffset = listState.firstVisibleItemScrollOffset
                val rawIndex = listState.firstVisibleItemIndex
                val currentFloatingCenter = rawIndex + (rawOffset / itemHeightPx)
                val distanceFromCenter = index - currentFloatingCenter

                val isSelected = actualNumber == currentCenterIndex && abs(distanceFromCenter) < 0.5f
                val rotation = (distanceFromCenter * 24f).coerceIn(-60f, 60f)
                val scale = (1f - abs(distanceFromCenter) * 0.18f).coerceIn(0.72f, 1.15f)
                val alpha = (1f - abs(distanceFromCenter) * 0.52f).coerceIn(0.12f, 1f)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(DRUM_ITEM_HEIGHT)
                        .graphicsLayer {
                            rotationX = rotation
                            scaleX = scale
                            scaleY = scale
                            cameraDistance = 12f * density.density
                        }
                        .alpha(alpha)
                        .clickable(
                            role = Role.Button,
                            onClick = {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(index)
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        GlowingText(
                            text = valueFormatter(actualNumber),
                            fontSize = 38.sp,
                            glowRadius = TaskChainDesignSystem.Space.extraSmall,
                            glowColor = TaskChainDesignSystem.Colors.primary,
                        )
                    } else {
                        Text(
                            text = valueFormatter(actualNumber),
                            style = TaskChainDesignSystem.TextStyles.display.copy(
                                fontSize = 32.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Normal,
                            ),
                            color = TaskChainDesignSystem.Colors.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
