package com.steeplesoft.giftbook.ui.general

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun SaveCancelButtons(
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    saveText: String = "Save",
    cancelText: String = "Cancel",
    saveEnabled: Boolean = true,
    saveTestTag: String = "save-action"
) {
    Row(
        modifier = modifier.padding(top = 5.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Button(
            onClick = onSave,
            enabled = saveEnabled,
            modifier = Modifier.weight(1f)
                .testTag(saveTestTag)
        ) {
            Text(saveText)
        }
        Button(
            onClick = onCancel,
            modifier = Modifier.weight(1f)
                .testTag("cancel-action")
        ) {
            Text(cancelText)
        }
    }
}
