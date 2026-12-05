package com.steeplesoft.giftbook.ui.occasion

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.update
import com.arkivanov.essenty.lifecycle.doOnResume
import com.steeplesoft.camper.components.Status
import com.steeplesoft.giftbook.data.repository.OccasionRepository
import com.steeplesoft.giftbook.model.Occasion
import com.steeplesoft.giftbook.ui.componentScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class OccasionListComponent(
    componentContext: ComponentContext
) : ComponentContext by componentContext, KoinComponent {
    private val occasionRepository: OccasionRepository by inject()

    val occasions: MutableValue<List<Occasion>> = MutableValue(emptyList())

    val requestStatus = MutableValue(Status.LOADING)
    private val scope = componentContext.componentScope()

    init {
        componentContext.doOnResume {
            scope.launch(Dispatchers.IO) {
                val list = occasionRepository.getFutureOccasions()
                occasions.update { list }
                requestStatus.update { Status.SUCCESS }
            }
        }
    }
}
