package com.steeplesoft.giftbook.ui.general

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag

@Composable
fun DeleteConfirmationDialog(
    showDialog: MutableState<Boolean>,
    itemName: String,
    onConfirm: () -> Unit,
    dialogTitle: String = "Confirmation",
    icon: ImageVector = Icons.Filled.QuestionMark
) {
    if (showDialog.value) {
        AlertDialog(
            onDismissRequest = { showDialog.value = false },
            modifier = Modifier.testTag("delete-confirmation-dialog"),
            icon = { Icon(icon, contentDescription = "Delete confirmation") },
            title = { Text(dialogTitle) },
            text = { Text("Are you sure you want to delete $itemName?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDialog.value = false
                        onConfirm()
                    },
                    modifier = Modifier.testTag("confirm-delete-action")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialog.value = false },
                    modifier = Modifier.testTag("cancel-delete-action")
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
