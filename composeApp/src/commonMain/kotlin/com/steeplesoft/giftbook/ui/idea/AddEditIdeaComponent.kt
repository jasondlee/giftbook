package com.steeplesoft.giftbook.ui.idea

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.steeplesoft.giftbook.NavigationConfig
import com.steeplesoft.giftbook.data.repository.GiftIdeaRepository
import com.steeplesoft.giftbook.form.IdeaForm
import com.steeplesoft.giftbook.form.parseNonNegativeInt
import com.steeplesoft.giftbook.ui.componentScope
import com.steeplesoft.giftbook.model.GiftIdea
import com.steeplesoft.giftbook.model.Recipient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Validates and persists a gift idea for the current recipient. */
class AddEditIdeaComponent(
    componentContext: ComponentContext,
    val recipient: Recipient,
    val idea: GiftIdea? = null
) : ComponentContext by componentContext, KoinComponent {
    private val nav : StackNavigation<NavigationConfig> by inject()
    private val ideaRepository: GiftIdeaRepository by inject()
    private val scope = componentContext.componentScope()

    val form = IdeaForm(idea)

    fun save() {
        scope.launch {
            form.validate(markAsChanged = true)
            if (form.isValid) {
                val title = form.title.state.value?.trim().orEmpty()
                val rawEstimatedCost = form.estimatedCost.state.value.orEmpty()
                val estimatedCost = parseNonNegativeInt(rawEstimatedCost)
                    ?: if (rawEstimatedCost.isBlank()) 0 else return@launch
                if (title.isEmpty()) return@launch

                val newIdea = GiftIdea(
                    id = idea?.id ?: 0,
                    title = title,
                    notes = form.notes.state.value ?: "",
                    recipientId = recipient.id,
                    estimatedCost = estimatedCost,
                )
                if (idea == null) {
                    newIdea.id = ideaRepository.insert(newIdea)
                } else {
                    ideaRepository.update(newIdea)
                }
                nav.pop()
            }
        }
    }

    fun cancel() {
        scope.launch {
            nav.pop()
        }
    }
}
