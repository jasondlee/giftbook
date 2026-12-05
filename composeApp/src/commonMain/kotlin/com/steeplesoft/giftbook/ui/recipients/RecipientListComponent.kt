package com.steeplesoft.giftbook.ui.recipients

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.update
import com.arkivanov.essenty.lifecycle.doOnResume
import com.steeplesoft.camper.components.Status
import com.steeplesoft.giftbook.data.repository.RecipientRepository
import com.steeplesoft.giftbook.model.Recipient
import com.steeplesoft.giftbook.ui.componentScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Loads the recipient list whenever its screen resumes. */
class RecipientListComponent(componentContext: ComponentContext): ComponentContext by componentContext, KoinComponent {
    private val recipientRepository: RecipientRepository by inject()
    val recipients = MutableValue(listOf<Recipient>())
    val requestStatus = MutableValue(Status.LOADING)
    private val scope = componentContext.componentScope()

    init {
        componentContext.doOnResume {
            scope.launch(Dispatchers.IO) {
                requestStatus.update { Status.LOADING }

                val list = recipientRepository.getAll()
                recipients.update { list }

                requestStatus.update { Status.SUCCESS }
            }
        }
    }
}
