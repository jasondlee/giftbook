package com.steeplesoft.giftbook.ui.purchase

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.essenty.lifecycle.doOnResume
import com.steeplesoft.giftbook.NavigationConfig
import com.steeplesoft.giftbook.data.repository.GiftIdeaRepository
import com.steeplesoft.giftbook.data.repository.OccasionRepository
import com.steeplesoft.giftbook.data.repository.RecipientRepository
import com.steeplesoft.giftbook.form.parseNonNegativeInt
import com.steeplesoft.giftbook.model.GiftIdea
import com.steeplesoft.giftbook.model.Occasion
import com.steeplesoft.giftbook.model.OccasionRecipient
import com.steeplesoft.giftbook.model.Recipient
import com.steeplesoft.giftbook.ui.componentScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Collects the minimum details needed to save a newly purchased gift. */
class AddPurchaseComponent(
    componentContext: ComponentContext
) : ComponentContext by componentContext, KoinComponent {
    private val nav: StackNavigation<NavigationConfig> by inject()
    private val recipientRepository: RecipientRepository by inject()
    private val occasionRepository: OccasionRepository by inject()
    private val giftIdeaRepository: GiftIdeaRepository by inject()
    private val scope = componentContext.componentScope()

    val recipients = MutableValue<List<Recipient>>(emptyList())
    val selectedRecipient = MutableValue(SelectedPurchaseRecipient())
    val occasions = MutableValue<List<Occasion>>(emptyList())
    val selectedOccasion = MutableValue(SelectedPurchaseOccasion())
    val existingGiftIdeas = MutableValue<List<GiftIdea>>(emptyList())
    val giftName = MutableValue("")
    val actualCost = MutableValue("")

    init {
        componentContext.doOnResume {
            scope.launch(Dispatchers.IO) {
                recipients.value = recipientRepository.getAll()
                occasions.value = occasionRepository.getFutureOccasions()
                existingGiftIdeas.value = giftIdeaRepository.getAll().distinctBy { it.title }
            }
        }
    }

    /** Updates the recipient selection without changing the independently selected occasion. */
    fun selectRecipient(recipient: Recipient) {
        selectedRecipient.value = SelectedPurchaseRecipient(recipient)
    }

    /** Selects an occasion from the future occasions available in the purchase form. */
    fun selectOccasion(occasion: Occasion) {
        if (occasions.value.any { it.id == occasion.id }) {
            selectedOccasion.value = SelectedPurchaseOccasion(occasion)
        }
    }

    /** Saves the gift as already purchased and returns to the previous screen. */
    fun save() {
        val recipient = selectedRecipient.value.value ?: return
        val occasion = selectedOccasion.value.value ?: return
        if (occasions.value.none { it.id == occasion.id }) return

        val title = giftName.value.trim()
        val costText = actualCost.value.trim()
        val cost = if (costText.isEmpty()) null else parseNonNegativeInt(costText) ?: return
        if (title.isEmpty()) return

        scope.launch {
            withContext(Dispatchers.IO) {
                val linkedRecipients = recipientRepository.getRecipientsForOccasion(occasion.id)
                if (linkedRecipients.none { it.recipientId == recipient.id }) {
                    occasionRepository.insertOccasionRecip(
                        OccasionRecipient(
                            occasionId = occasion.id,
                            recipientId = recipient.id,
                            targetCount = 0,
                            targetCost = 0
                        )
                    )
                }
                giftIdeaRepository.insert(
                    GiftIdea(
                        id = 0,
                        title = title,
                        recipientId = recipient.id,
                        occasionId = occasion.id,
                        estimatedCost = 0,
                        actualCost = cost
                    )
                )
            }
            nav.pop()
        }
    }

    /** Cancels quick purchase entry without changing stored data. */
    fun cancel() {
        nav.pop()
    }
}

/** Holds the optional recipient selection in a non-null Decompose value. */
data class SelectedPurchaseRecipient(val value: Recipient? = null)

/** Holds the optional occasion selection in a non-null Decompose value. */
data class SelectedPurchaseOccasion(val value: Occasion? = null)
