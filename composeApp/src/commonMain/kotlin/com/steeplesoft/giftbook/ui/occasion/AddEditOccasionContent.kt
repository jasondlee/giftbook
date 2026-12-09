package com.steeplesoft.giftbook.ui.occasion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.steeplesoft.camper.fields.ComboBoxField
import com.steeplesoft.camper.fields.DateField
import com.steeplesoft.camper.fields.TextField
import com.steeplesoft.giftbook.theme.Spacing
import com.steeplesoft.giftbook.ui.general.SaveCancelButtons
import com.steeplesoft.giftbook.ui.general.StandardHeader

@Composable
fun AddEditOccasion(
    component: AddEditOccasionComponent,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        val form = component.form
        LaunchedEffect(form.name.state.value) {
            component.onNameChanged(form.name.state.value)
        }
        LaunchedEffect(form.eventType.state.value) {
            component.onEventTypeChanged(form.eventType.state.value)
        }
        LazyColumn(
            modifier = modifier.padding(Spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing.fieldSpacing)
        ) {
            item {
                StandardHeader(text = component.occasion?.let { "Edit Occasion" } ?: "Add New Occasion")
                TextField(
                    label = "Occasion Name",
                    form = form,
                    modifier = Modifier.testTag("occasion-name-field"),
                    fieldState = form.name,
                ).Field()

                Column(modifier = Modifier.testTag("event-type-field")) {
                    ComboBoxField(
                        modifier = Modifier.padding(bottom = Spacing.internalPadding),
                        label = "Event Type",
                        form = component.form,
                        fieldState = component.form.eventType
                    ).Field()
                }

                DateField(
                    label = "Occasion Date",
                    form = form,
                    modifier = Modifier.testTag("occasion-date-field"),
                    fieldState = form.eventDate
                ).Field()

                SaveCancelButtons(
                    onSave = { component.save() },
                    onCancel = { component.cancel() }
                )
            }
        }
    }
}
