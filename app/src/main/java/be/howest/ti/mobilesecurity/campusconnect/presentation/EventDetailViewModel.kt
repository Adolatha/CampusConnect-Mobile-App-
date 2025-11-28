package be.howest.ti.mobilesecurity.campusconnect.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.EventDto
import be.howest.ti.mobilesecurity.campusconnect.data.repository.EventsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    private val eventsRepository: EventsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<EventDetailUiState>(EventDetailUiState.Loading)
    val uiState: StateFlow<EventDetailUiState> = _uiState.asStateFlow()

    /**
     * Load event details by ID
     */
    fun loadEvent(eventId: Int) {
        viewModelScope.launch {
            _uiState.value = EventDetailUiState.Loading
            val event = eventsRepository.getEventById(eventId)
            _uiState.value = if (event != null) {
                EventDetailUiState.Success(event)
            } else {
                EventDetailUiState.Error("Event not found")
            }
        }
    }
}

/**
 * UI state for event detail screen
 */
sealed class EventDetailUiState {
    object Loading : EventDetailUiState()
    data class Success(val event: EventDto) : EventDetailUiState()
    data class Error(val message: String) : EventDetailUiState()
}

