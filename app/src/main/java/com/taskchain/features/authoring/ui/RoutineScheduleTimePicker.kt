package com.taskchain.features.authoring.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cyberpunkandroid.components.CyberButtonSize
import com.example.cyberpunkandroid.components.CyberButtonStyle
import com.example.cyberpunkandroid.components.CyberCard
import com.example.cyberpunkandroid.components.CyberModal
import com.example.cyberpunkandroid.icons.CyberIcon
import com.taskchain.R
import com.taskchain.core.designsystem.CyberButton
import com.taskchain.core.designsystem.TaskChainDesignSystem
import com.taskchain.core.designsystem.pressAction
import com.taskchain.core.ui.SECONDS_PER_MINUTE
import java.util.Locale

/**
 * Pure conversion utilities between 24-hour time-of-day values and 12-hour AM/PM representations.
 */
object ScheduleTimeConverter {
    fun to12Hour(hour24: Int): Pair<Int, Boolean> {
        val safeHour = hour24.coerceIn(0, 23)
        val isPm = safeHour >= 12
        val hour12 = when (val h = safeHour % 12) {
            0 -> 12
            else -> h
        }
        return hour12 to isPm
    }

    fun to24Hour(hour12: Int, isPm: Boolean): Int {
        val safeHour12 = hour12.coerceIn(1, 12)
        return when {
            isPm -> if (safeHour12 == 12) 12 else safeHour12 + 12
            else -> if (safeHour12 == 12) 0 else safeHour12
        }
    }
}

/**
 * Cyberpunk-styled AM/PM icon button that displays sun/moon vectors and flips period state when clicked.
 */
@Composable
fun AmPmSwitchIcon(
    isPm: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeColor = if (isPm) TaskChainDesignSystem.Colors.info else TaskChainDesignSystem.Colors.primary
    val iconRes = if (isPm) R.drawable.ic_moon_pm else R.drawable.ic_sun_am
    val label = if (isPm) "PM" else "AM"

    Box(
        modifier = modifier
            .height(DRUM_ITEM_HEIGHT)
            .clip(TaskChainDesignSystem.Shapes.panel)
            .background(
                activeColor.copy(alpha = 0.12f),
                TaskChainDesignSystem.Shapes.panel,
            )
            .border(
                TaskChainDesignSystem.Strokes.hairline,
                activeColor.copy(alpha = 0.75f),
                TaskChainDesignSystem.Shapes.panel,
            )
            .clickable(
                role = Role.Button,
                onClick = pressAction(onToggle),
            )
            .padding(horizontal = TaskChainDesignSystem.Space.smallMedium),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TaskChainDesignSystem.Space.small),
        ) {
            CyberIcon(
                iconRes = iconRes,
                contentDescription = label,
                tint = activeColor,
                size = TaskChainDesignSystem.Sizes.iconMedium,
            )
            Text(
                text = label,
                style = TaskChainDesignSystem.TextStyles.display.copy(
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                ),
                color = activeColor,
            )
        }
    }
}

/**
 * Repeating schedule time trigger and summary inside the routine builder repeating editor.
 * Clicking the time digits opens the number picker modal; clicking the AM/PM icon switches period directly.
 */
@Composable
fun ScheduleTimeSelector(
    hour: Int,
    minute: Int,
    onOpenPicker: () -> Unit,
    onToggleAmPm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (hour12, isPm) = ScheduleTimeConverter.to12Hour(hour)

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
            Text(
                text = String.format(Locale.ROOT, "%02d:%02d", hour12, minute),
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

            AmPmSwitchIcon(
                isPm = isPm,
                onToggle = onToggleAmPm,
            )
        }
    }
}

/**
 * Cyberpunk modal dialog for selecting recurring schedule time using 3D cylindrical drum
 * number pickers for hours (1..12) and minutes (00..59), along with an interactive AM/PM switch icon.
 */
@Composable
fun RoutineScheduleTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    val spacing = TaskChainDesignSystem.spacing()

    val (initHour12, initIsPm) = ScheduleTimeConverter.to12Hour(initialHour)
    var hour12 by rememberSaveable { mutableIntStateOf(initHour12) }
    var minute by rememberSaveable { mutableIntStateOf(initialMinute) }
    var isPm by rememberSaveable { mutableStateOf(initIsPm) }

    CyberModal(
        title = stringResource(R.string.authoring_schedule_time_title),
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
                // Hours wheel (1..12)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.authoring_time_hours).uppercase(),
                        style = TaskChainDesignSystem.TextStyles.terminalLabel.copy(fontSize = 11.sp, letterSpacing = 1.sp),
                        color = TaskChainDesignSystem.Colors.textSecondary,
                        modifier = Modifier.padding(bottom = TaskChainDesignSystem.Space.extraSmall),
                    )
                    CyberNumberPicker(
                        count = 12,
                        value = hour12 - 1,
                        onValueChange = { hour12 = it + 1 },
                        wrapAround = true,
                        drumWidth = 92.dp,
                        valueFormatter = { String.format(Locale.ROOT, "%02d", it + 1) },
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
                    modifier = Modifier.padding(horizontal = TaskChainDesignSystem.Space.smallMedium),
                )

                // Minutes wheel (00..59)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.authoring_duration_minutes).uppercase(),
                        style = TaskChainDesignSystem.TextStyles.terminalLabel.copy(fontSize = 11.sp, letterSpacing = 1.sp),
                        color = TaskChainDesignSystem.Colors.textSecondary,
                        modifier = Modifier.padding(bottom = TaskChainDesignSystem.Space.extraSmall),
                    )
                    CyberNumberPicker(
                        count = SECONDS_PER_MINUTE.toInt(),
                        value = minute,
                        onValueChange = { minute = it },
                        wrapAround = true,
                        drumWidth = 92.dp,
                        valueFormatter = { String.format(Locale.ROOT, "%02d", it) },
                    )
                }

                Spacer(modifier = Modifier.width(TaskChainDesignSystem.Space.smallMedium))

                // AM/PM icon toggle
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "AM/PM",
                        style = TaskChainDesignSystem.TextStyles.terminalLabel.copy(fontSize = 11.sp, letterSpacing = 1.sp),
                        color = TaskChainDesignSystem.Colors.textSecondary,
                        modifier = Modifier.padding(bottom = TaskChainDesignSystem.Space.extraSmall),
                    )
                    AmPmSwitchIcon(
                        isPm = isPm,
                        onToggle = { isPm = !isPm },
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
                        val finalHour24 = ScheduleTimeConverter.to24Hour(hour12, isPm)
                        onConfirm(finalHour24, minute)
                    },
                ) {
                    Text(stringResource(R.string.authoring_duration_apply))
                }
            }
        }
    }
}
