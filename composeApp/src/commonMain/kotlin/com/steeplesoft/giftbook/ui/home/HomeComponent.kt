package com.steeplesoft.giftbook.ui.home

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pushToFront
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.update
import com.arkivanov.essenty.lifecycle.doOnResume
import com.steeplesoft.camper.components.Status
import com.steeplesoft.giftbook.NavigationConfig
import com.steeplesoft.giftbook.data.repository.OccasionRepository
import com.steeplesoft.giftbook.data.preferences.UserPreferencesRepository
import com.steeplesoft.giftbook.model.Occasion
import com.steeplesoft.giftbook.model.OccasionProgress
import com.steeplesoft.giftbook.model.toOccasionProgress
import com.steeplesoft.giftbook.ui.componentScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class HomeComponent(
    componentContext: ComponentContext,
    var occasionId: Long? = null
) : ComponentContext by componentContext, KoinComponent {
    private val occasionRepository: OccasionRepository by inject()
    private val userPreferencesRepository: UserPreferencesRepository by inject()
    private val nav: StackNavigation<NavigationConfig> by inject()

    val occasions = MutableValue(listOf<Occasion>())
    val requestStatus = MutableValue(Status.LOADING)
    val occasionProgress: MutableValue<List<OccasionProgress>> = MutableValue(emptyList())
    val selectedOccasion = MutableValue(SelectedOccasion())
    private val scope = componentContext.componentScope()

    init {
        componentContext.doOnResume {
            scope.launch(Dispatchers.IO) {
                requestStatus.update { Status.LOADING }

                val list = occasionRepository.getFutureOccasions()
                val storedOccasionId =
                    if (occasionId == null) userPreferencesRepository.getSelectedOccasionId() else null
                val selectedOccasion = occasionId?.let { occasionRepository.getOccasion(it) }
                    ?: list.firstOrNull { it.id == storedOccasionId }
                    ?: list.firstOrNull()

                occasions.update { list }
                this@HomeComponent.selectedOccasion.update { SelectedOccasion(selectedOccasion) }

                selectedOccasion?.let { occasion ->
                    userPreferencesRepository.setSelectedOccasionId(occasion.id)
                    val progress = occasionRepository.getProgress(occasion.id).map { it.toOccasionProgress() }
                    occasionProgress.update { progress }
                }

                requestStatus.update { Status.SUCCESS }
            }
        }
    }

    fun onOccasionChange(newValue: Occasion) {
        scope.launch(Dispatchers.IO) {
            selectedOccasion.update { SelectedOccasion(newValue) }
            userPreferencesRepository.setSelectedOccasionId(newValue.id)
            val list = occasionRepository.getProgress(newValue.id).map { it.toOccasionProgress() }

            occasionProgress.update { list }
        }
    }

    fun addRecipient() {
        selectedOccasion.value.value?.let {
            nav.pushToFront(NavigationConfig.AddEditOccasionRecipient(it))
        }
    }
}

data class SelectedOccasion(val value: Occasion? = null)
