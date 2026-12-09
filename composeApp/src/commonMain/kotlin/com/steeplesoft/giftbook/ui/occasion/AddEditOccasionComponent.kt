package com.steeplesoft.giftbook.ui.occasion

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.steeplesoft.giftbook.NavigationConfig
import com.steeplesoft.giftbook.data.repository.OccasionRepository
import com.steeplesoft.giftbook.form.OccasionForm
import com.steeplesoft.giftbook.form.EventTypeOption
import com.steeplesoft.giftbook.now
import com.steeplesoft.giftbook.model.EventType
import com.steeplesoft.giftbook.model.Occasion
import com.steeplesoft.giftbook.ui.componentScope
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AddEditOccasionComponent(
    componentContext: ComponentContext,
    val occasion: Occasion?
) : ComponentContext by componentContext, KoinComponent {
    private val nav : StackNavigation<NavigationConfig> by inject()
    private val occasionRepository: OccasionRepository by inject()
    private val scope = componentContext.componentScope()

    val form = OccasionForm(occasion)

    /** Fills the date and event type when a newly entered name matches a supported fixed-date holiday. */
    fun onNameChanged(name: String?) {
        if (occasion != null) return
        val normalizedName = name?.trim()?.lowercase().orEmpty()
        val holidayName = normalizedName.substringBeforeLast(' ').takeIf {
            normalizedName.substringAfterLast(' ').toIntOrNull() != null
        } ?: normalizedName
        val type = when (holidayName) {
            "christmas" -> EventType.CHRISTMAS
            "valentine's day", "valentine’s day", "valentines day" -> EventType.VALENTINES
            else -> return
        }
        populateHoliday(type)
    }

    /** Fills the next date and a year-qualified name when a supported holiday type is selected. */
    fun onEventTypeChanged(option: EventTypeOption?) {
        if (occasion != null) return
        val type = option?.eventType ?: return
        if (type == EventType.CHRISTMAS || type == EventType.VALENTINES) populateHoliday(type)
    }

    private fun populateHoliday(type: EventType) {
        val today = LocalDate.now()
        val thisYearDate = when (type) {
            EventType.CHRISTMAS -> LocalDate(today.year, 12, 25)
            EventType.VALENTINES -> LocalDate(today.year, 2, 14)
            else -> return
        }
        val eventDate = if (thisYearDate >= today) thisYearDate else thisYearDate + DatePeriod(years = 1)
        form.eventType.state.value = EventTypeOption.of(type)
        form.eventDate.state.value = eventDate
        form.name.state.value = "${type.label} ${eventDate.year}"
    }

    fun save() {
        scope.launch {
            form.validate(markAsChanged = true)
            val name = form.name.state.value?.trim().orEmpty()
            val eventDate = form.eventDate.state.value
            val eventType = form.eventType.state.value?.eventType
            if (!form.isValid || name.isEmpty() || eventDate == null || eventType == null) return@launch

            val newOccasion = Occasion(
                id = occasion?.id ?: 0,
                name = name,
                eventDate = eventDate,
                eventType = eventType
            )

            if (occasion == null) {
                newOccasion.id = occasionRepository.insert(newOccasion)
            } else {
                occasionRepository.update(newOccasion)
            }

            nav.pop()
        }
    }

    fun cancel() {
        scope.launch {
            nav.pop()
        }
    }
}
