@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.taskchain.core.ui
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import com.taskchain.core.designsystem.TaskChainDesignSystem
import com.taskchain.core.designsystem.LocalUiComponents

/**
 * Renders a labeled setting as a single accessible toggle row using the active UI provider.
 * Reflows the label above the switch on narrow widths or large font scales.
 *
 * @param label Visible and accessible setting name.
 * @param checked Current externally owned state.
 * @param onCheckedChange Callback invoked when the row is toggled.
 */
@Composable
internal fun LabeledSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val ui = LocalUiComponents.current
    val spacing = TaskChainDesignSystem.spacing()
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = TaskChainDesignSystem.Sizes.touchTarget)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .semantics(mergeDescendants = true) {},
    ) {
        val stack = shouldStackAdaptiveRow(
            maxWidth = maxWidth,
            fontScale = fontScale,
            minWideWidth = ADAPTIVE_SWITCH_MIN_WIDTH,
            maxRowFontScale = ADAPTIVE_SWITCH_MAX_FONT_SCALE,
        )
        if (stack) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                Text(label, modifier = Modifier.fillMaxWidth())
                ui.switch(checked, null, Modifier.clearAndSetSemantics {})
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, modifier = Modifier.weight(1f).padding(end = spacing.small))
                ui.switch(checked, null, Modifier.clearAndSetSemantics {})
            }
        }
    }
}

internal const val SECONDS_PER_MINUTE = 60L
