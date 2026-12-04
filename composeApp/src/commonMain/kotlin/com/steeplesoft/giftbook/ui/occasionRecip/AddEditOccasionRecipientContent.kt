package com.steeplesoft.giftbook.ui.occasionRecip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.arkivanov.decompose.value.update
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.steeplesoft.giftbook.theme.Spacing
import com.steeplesoft.giftbook.theme.Typography
import com.steeplesoft.camper.components.AsyncLoad
import com.steeplesoft.camper.components.ComboBox
import com.steeplesoft.camper.fields.IntegerField
import com.steeplesoft.giftbook.model.Recipient
import com.steeplesoft.giftbook.ui.general.SaveCancelButtons
import com.steeplesoft.giftbook.ui.general.StandardHeader

@Composable
fun AddEditOccasionRecipient(
    component: AddEditOccasionRecipientComponent,
    modifier: Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.fieldSpacing)
    ) {
        val status by component.requestStatus.subscribeAsState()

        AsyncLoad(status) {
            val form = component.form
            val recipientSelection by component.recipient.subscribeAsState()
            val selectedRecipient = recipientSelection.value

            Text(
                buildAnnotatedString {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("Occasion: ")
                    }
                    append(component.occasion.name)
                },
                fontSize = Typography.primaryTextSize,
            )

            if (selectedRecipient != null) {
                Text(
                    buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Recipient: ")
                        }
                            append(selectedRecipient.name)
                    },
                    fontSize = Typography.primaryTextSize,
                )
            } else {
                val recipients by component.recipients.subscribeAsState()

                Column(modifier = Modifier.testTag("association-recipient-field")) {
                    ComboBox(label = "Recipient",
                        selected = selectedRecipient,
                        onChange = { newValue ->
                            component.recipient.update { RecipientSelection(newValue) }
                        },
                        items = recipients,
                        itemLabel = { recip -> recip?.name ?: "--" }
                    )
                }
            }

            IntegerField(
                label = "Target Count",
                form = form,
                modifier = Modifier.testTag("target-count-field"),
                fieldState = form.count,
            ).Field()

            IntegerField(
                label = "Target Cost",
                form = form,
                modifier = Modifier.testTag("target-cost-field"),
                fieldState = form.cost,
            ).Field()

            SaveCancelButtons(
                onSave = { component.save() },
                onCancel = { component.cancel() }
            )
        }
    }
}
