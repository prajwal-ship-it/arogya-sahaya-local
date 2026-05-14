package com.arogyasahaya.local.viewmodel

import androidx.lifecycle.*
import com.arogyasahaya.local.database.HealthEventEntity
import com.arogyasahaya.local.model.HealthEvent
import com.arogyasahaya.local.repository.EventRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

class AshaViewModel(private val repository: EventRepository) : ViewModel() {

    private val selectedDate = MutableStateFlow<String?>(null)

    val events: LiveData<List<HealthEvent>> = repository.allEvents
        .combine(selectedDate) { entities, date ->
            val eventList = if (entities.isEmpty()) {
                getInitialEvents()
            } else {
                entities.map { entity ->
                    HealthEvent(
                        id = entity.id,
                        name = entity.name,
                        date = entity.date,
                        time = entity.time,
                        location = entity.location,
                        category = entity.category,
                        description = entity.description,
                        lat = entity.lat,
                        lng = entity.lng
                    )
                }
            }
            
            if (date == null) {
                eventList
            } else {
                eventList.map { it.copy(isHighlighted = it.date == date) }
            }
        }.asLiveData()

    private fun getInitialEvents(): List<HealthEvent> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val today = sdf.format(calendar.time)
        return listOf(
            HealthEvent(1, "Free BP Check Camp", today, "09:00 AM", "PHC Main Block", "BP CHECKUP", "Free blood pressure checking."),
            HealthEvent(2, "ASHA Worker House Visit", today, "04:30 PM", "Your Home", "HEALTH VISIT", "Routine monthly checkup.")
        )
    }

    fun highlightEventForDate(dateString: String) {
        selectedDate.value = dateString
    }

    fun addEvent(event: HealthEvent) {
        viewModelScope.launch {
            repository.insert(
                HealthEventEntity(
                    name = event.name,
                    date = event.date,
                    time = event.time,
                    location = event.location,
                    category = event.category,
                    description = event.description,
                    lat = event.lat,
                    lng = event.lng
                )
            )
        }
    }
}

class AshaViewModelFactory(private val repository: EventRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AshaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AshaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
