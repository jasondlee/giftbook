package com.steeplesoft.giftbook.ui.general

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag

@Composable
fun ActionButton(
    icon: ImageVector = Icons.Filled.Add,
    contentDescription: String = "Add",
    onAddOccasion: () -> Unit,
    onAddRecipient: () -> Unit,
    onAddIdea: () -> Unit,
    onAddPurchase: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    androidx.compose.foundation.layout.Box {
        FloatingActionButton(
            onClick = { expanded = true },
            modifier = Modifier.testTag("add-action")
        ) {
            Icon(icon, contentDescription = contentDescription)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf(
                "Occasion" to onAddOccasion,
                "Recipient" to onAddRecipient,
                "Idea" to onAddIdea,
                "Purchase" to onAddPurchase
            ).forEach { (label, action) ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        expanded = false
                        action()
                    }
                )
            }
        }
    }
}
