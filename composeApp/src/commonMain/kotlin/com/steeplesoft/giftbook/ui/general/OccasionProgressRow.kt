package com.steeplesoft.giftbook.ui.general

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import com.steeplesoft.giftbook.theme.Spacing

/**
 * Displays count and cost progress in shared columns so both rows align.
 *
 * A non-positive target is treated as unset so the indicator remains safe and empty.
 */
@Composable
fun OccasionProgressRow(
    targetCount: Int,
    actualCount: Int,
    targetCost: Int,
    actualCost: Int,
) {
    Layout(content = {
        Text("Number")
        LinearProgressIndicator(
            progress = { progressFraction(actualCount, targetCount) },
        )
        Text(progressText(actualCount, targetCount))
        Text("Cost")
        LinearProgressIndicator(
            progress = { progressFraction(actualCost, targetCost) },
        )
        Text(progressText(actualCost, targetCost, "$"))
    }) { measurables, constraints ->
        val textConstraints = constraints.copy(minWidth = 0, minHeight = 0, maxWidth = Constraints.Infinity)
        val labels = listOf(measurables[0], measurables[3]).map { it.measure(textConstraints) }
        val values = listOf(measurables[2], measurables[5]).map { it.measure(textConstraints) }
        val labelWidth = labels.maxOf { it.width }
        val valueWidth = values.maxOf { it.width }
        val gap = Spacing.internalPadding.roundToPx()
        val indicatorWidth = (constraints.maxWidth - labelWidth - valueWidth - 2 * gap).coerceAtLeast(0)
        val indicators = listOf(measurables[1], measurables[4]).map {
            it.measure(Constraints.fixedWidth(indicatorWidth))
        }
        val rowHeights = labels.indices.map { index ->
            maxOf(labels[index].height, indicators[index].height, values[index].height)
        }

        layout(constraints.maxWidth, rowHeights.sum()) {
            var top = 0
            labels.indices.forEach { index ->
                labels[index].placeRelative(0, top + (rowHeights[index] - labels[index].height) / 2)
                indicators[index].placeRelative(
                    labelWidth + gap,
                    top + (rowHeights[index] - indicators[index].height) / 2,
                )
                values[index].placeRelative(
                    labelWidth + gap + indicatorWidth + gap + valueWidth - values[index].width,
                    top + (rowHeights[index] - values[index].height) / 2,
                )
                top += rowHeights[index]
            }
        }
    }
}

/**
 * Calculates indicator progress while guarding absent targets and the valid indicator range.
 */
internal fun progressFraction(actualNumber: Int, targetNumber: Int): Float =
    if (targetNumber > 0) {
        (actualNumber.toFloat() / targetNumber).coerceIn(0f, 1f)
    } else {
        0f
    }

/**
 * Formats the actual and target values, replacing an absent target with an em dash.
 */
internal fun progressText(actualNumber: Int, targetNumber: Int, prefix: String = ""): String {
    val targetText = if (targetNumber > 0) "$prefix$targetNumber" else "—"
    return "$prefix$actualNumber / $targetText"
}
