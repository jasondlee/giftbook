package com.steeplesoft.giftbook.ui.idea

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.replaceCurrent
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.essenty.lifecycle.doOnResume
import com.steeplesoft.giftbook.NavigationConfig
import com.steeplesoft.giftbook.data.repository.RecipientRepository
import com.steeplesoft.giftbook.model.Recipient
import com.steeplesoft.giftbook.ui.componentScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Lets the user choose who an idea belongs to when navigation has no recipient context. */
class SelectIdeaRecipientComponent(
    componentContext: ComponentContext
) : ComponentContext by componentContext, KoinComponent {
    private val nav: StackNavigation<NavigationConfig> by inject()
    private val recipientRepository: RecipientRepository by inject()
    private val scope = componentContext.componentScope()

    val recipients = MutableValue<List<Recipient>>(emptyList())

    init {
        componentContext.doOnResume {
            scope.launch(Dispatchers.IO) {
                recipients.value = recipientRepository.getAll()
            }
        }
    }

    /** Opens the existing idea editor for the selected recipient. */
    fun selectRecipient(recipient: Recipient) {
        nav.replaceCurrent(NavigationConfig.AddEditIdea(recipient))
    }

    /** Returns to the screen from which recipient selection was opened. */
    fun cancel() {
        nav.pop()
    }
}
