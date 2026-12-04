package com.steeplesoft.giftbook.ui.purchase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.steeplesoft.camper.components.ComboBox
import com.steeplesoft.giftbook.form.parseNonNegativeInt
import com.steeplesoft.giftbook.model.Occasion

/** Provides a compact form for recording a purchased gift directly. */
@Composable
fun AddPurchaseContent(
    component: AddPurchaseComponent,
    modifier: Modifier = Modifier
) {
    val recipients by component.recipients.subscribeAsState()
    val recipientSelection by component.selectedRecipient.subscribeAsState()
    val selectedRecipient = recipientSelection.value
    val occasions by component.occasions.subscribeAsState()
    val occasionSelection by component.selectedOccasion.subscribeAsState()
    val selectedOccasion = occasionSelection.value
    val giftName by component.giftName.subscribeAsState()
    val actualCost by component.actualCost.subscribeAsState()
    val validCost = actualCost.isBlank() || parseNonNegativeInt(actualCost.trim()) != null

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Add purchase")
        if (recipients.isEmpty()) {
            Text("Add a recipient before recording a purchase.")
        } else {
            Column(modifier = Modifier.testTag("purchase-recipient-picker")) {
                ComboBox(
                    label = "Recipient",
                    selected = selectedRecipient,
                    onChange = { recipient -> recipient?.let(component::selectRecipient) },
                    items = recipients,
                    itemLabel = { it?.name ?: "--" }
                )
            }
        }

        Column(modifier = Modifier.testTag("purchase-occasion-picker")) {
            ComboBox(
                label = "Occasion",
                selected = selectedOccasion,
                onChange = { occasion -> occasion?.let(component::selectOccasion) },
                items = occasions,
                itemLabel = { occasion -> occasion?.let(::occasionLabel) ?: "--" }
            )
        }
        if (occasions.isEmpty()) {
            Text("No occasions have been created yet.")
        }

        if (recipients.isNotEmpty()) {
            OutlinedTextField(
                value = giftName,
                onValueChange = { component.giftName.value = it },
                label = { Text("Gift name") },
                modifier = Modifier.fillMaxWidth().testTag("purchase-gift-name"),
                singleLine = true
            )
            OutlinedTextField(
                value = actualCost,
                onValueChange = { component.actualCost.value = it },
                label = { Text("Cost (optional)") },
                modifier = Modifier.fillMaxWidth().testTag("purchase-actual-cost"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = !validCost,
                supportingText = {
                    if (!validCost) Text("Enter a non-negative whole number.")
                }
            )
        }
        Button(
            modifier = Modifier.fillMaxWidth().testTag("save-purchase-action"),
            enabled = selectedRecipient != null && selectedOccasion != null &&
                giftName.isNotBlank() && validCost,
            onClick = component::save
        ) {
            Text("Save purchase")
        }
        Button(
            modifier = Modifier.fillMaxWidth().testTag("cancel-action"),
            onClick = component::cancel
        ) {
            Text("Cancel")
        }
    }
}

/** Combines an occasion name with its date so similarly named events are distinguishable. */
private fun occasionLabel(occasion: Occasion): String = "${occasion.name} (${occasion.eventDate})"
