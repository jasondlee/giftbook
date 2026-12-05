package com.steeplesoft.giftbook.ui.occasionRecip

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.update
import com.arkivanov.essenty.lifecycle.doOnResume
import com.steeplesoft.camper.components.Status
import com.steeplesoft.giftbook.NavigationConfig
import com.steeplesoft.giftbook.data.repository.OccasionRepository
import com.steeplesoft.giftbook.data.repository.RecipientRepository
import com.steeplesoft.giftbook.form.OccasionRecipForm
import com.steeplesoft.giftbook.model.Occasion
import com.steeplesoft.giftbook.model.OccasionRecipient
import com.steeplesoft.giftbook.model.Recipient
import com.steeplesoft.giftbook.ui.componentScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AddEditOccasionRecipientComponent(
    val componentContext: ComponentContext,
    val occasion: Occasion,
    initialRecipient: Recipient? = null,
    initialOccasionRecipient: OccasionRecipient? = null
) : ComponentContext by componentContext, KoinComponent {
    private val nav: StackNavigation<NavigationConfig> by inject()
    private val occasionRepository: OccasionRepository by inject()
    private val recipientRepository: RecipientRepository by inject()

    val recipient = MutableValue<RecipientSelection>(RecipientSelection(initialRecipient))
    val occasionRecipient = MutableValue<OccasionRecipientState>(OccasionRecipientState(initialOccasionRecipient))
    var form = OccasionRecipForm(occasionRecipient.value.value)
    val requestStatus: MutableValue<Status> = MutableValue(Status.LOADING)
    val recipients: MutableValue<List<Recipient>> = MutableValue(emptyList())
    private val scope = componentContext.componentScope()

    init {
        componentContext.doOnResume {
            scope.launch(Dispatchers.IO) {
                if (recipient.value.value == null) {
                    val allRecips = recipientRepository.getAll()
                    val recipsForOccasion = recipientRepository.getRecipientListForOccasion(occasion.id).map { it.id }
                    val available = allRecips.filter { !recipsForOccasion.contains(it.id) }
                    recipients.update { available }
                }

                if (recipient.value.value != null && occasionRecipient.value.value == null) {
                    val loadedOccasionRecipient = recipientRepository.getRecipientForOccasion(
                        occasion.id,
                        recipient.value.value!!.id
                    )
                    occasionRecipient.update { OccasionRecipientState(loadedOccasionRecipient) }
                }

                if (occasionRecipient.value.value != null) {
                    form = OccasionRecipForm(occasionRecipient.value.value)
                }

                requestStatus.update { Status.SUCCESS }
            }
        }
    }

    fun save() {
        scope.launch {
            form.validate(markAsChanged = true)
            if (form.isValid) {
                recipient.value.value?.let { recip ->
                    val or = OccasionRecipient(
                        occasionId = occasion.id,
                        recipientId = recip.id,
                        targetCost = form.cost.state.value ?: 0,
                        targetCount = form.count.state.value ?: 0
                    )

                    if (occasionRecipient.value.value != null) {
                        occasionRepository.updateOccasionRecip(or)
                    } else {
                        occasionRepository.insertOccasionRecip(or)
                    }

                    nav.pop()
                }
            }
        }
    }

    fun cancel() {
        scope.launch {
            nav.pop()
        }
    }
}

data class RecipientSelection(val value: Recipient? = null)

data class OccasionRecipientState(val value: OccasionRecipient? = null)
