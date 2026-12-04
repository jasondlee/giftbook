package com.steeplesoft.giftbook.ui.general

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.steeplesoft.giftbook.theme.Spacing

/**
 * Displays a labeled progress bar with the actual and target values beside it.
 *
 * A non-positive target is treated as unset so the indicator remains safe and empty.
 */
@Composable
fun OccasionProgressRow(
    label: String,
    targetNumber: Int,
    actualNumber: Int,
    valuePrefix: String = "",
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(0.2f))
        LinearProgressIndicator(
            progress = { progressFraction(actualNumber, targetNumber) },
            modifier = Modifier.weight(0.8f),
        )
        Text(
            text = progressText(actualNumber, targetNumber, valuePrefix),
            modifier = Modifier.padding(start = Spacing.internalPadding),
        )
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
