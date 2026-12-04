package com.steeplesoft.giftbook.ui.idea

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState

/** Displays recipients so a new idea can be attached to the chosen person. */
@Composable
fun SelectIdeaRecipientContent(
    component: SelectIdeaRecipientComponent,
    modifier: Modifier = Modifier
) {
    val recipients by component.recipients.subscribeAsState()

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Choose a recipient for this idea")
        if (recipients.isEmpty()) {
            Text("Add a recipient before adding an idea.")
        } else {
            LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                items(recipients, key = { it.id }) { recipient ->
                    Text(
                        text = recipient.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { component.selectRecipient(recipient) }
                            .testTag("idea-recipient-${recipient.id}")
                            .padding(vertical = 12.dp)
                    )
                }
            }
        }
        Button(
            modifier = Modifier.fillMaxWidth().testTag("cancel-action"),
            onClick = component::cancel
        ) {
            Text("Cancel")
        }
    }
}
