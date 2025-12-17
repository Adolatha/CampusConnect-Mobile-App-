package be.howest.ti.mobilesecurity.campusconnect.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.EventDto
import be.howest.ti.mobilesecurity.campusconnect.domain.EventsRepository
import be.howest.ti.mobilesecurity.campusconnect.domain.repository.AuthRepository
import be.howest.ti.mobilesecurity.campusconnect.data.repository.implementation.AuthRepositoryNetworkImpl
import be.howest.ti.mobilesecurity.campusconnect.data.repository.implementation.EventsRepositoryNetworkImpl

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val eventsRepository: EventsRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventsUiState())
    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()
    private val _joinSuccess = MutableStateFlow<String?>(null)
    val joinSuccess: StateFlow<String?> = _joinSuccess.asStateFlow()

    private val _myEvents = MutableStateFlow<List<EventDto>>(emptyList())
    val myEvents: StateFlow<List<EventDto>> = _myEvents


    init {
        // Observe events from database (reactive updates)
        observeEvents()
        // Fetch fresh events from API
        loadEvents()
    }

    /**
     * Observes events from local database.
     * UI automatically updates when database changes.
     */
    private fun observeEvents() {
        viewModelScope.launch {
            eventsRepository.getAllEvents().collect { events ->
                _uiState.value = _uiState.value.copy(events = events)
            }
        }
    }

    /**
     * Fetches fresh events from CampusConnect API.
     * API response is cached in database, triggering UI update via Flow.
     */
    fun loadEvents() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                Log.d("EventsViewModel", "Fetching events from API...")
                // Fetch from API: GET http://10.0.2.2:5000/api/v1/events
                val result = eventsRepository.fetchEvents()

                if (result.isSuccess) {
                    // Success! Events are now cached in database
                    // observeEvents() Flow will automatically update UI
                    Log.d("EventsViewModel", "Events fetched successfully")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                } else {
                    val exception = result.exceptionOrNull()
                    val errorMsg = when (exception) {
                        is UnknownHostException -> "Cannot reach server. Make sure the API is running at http://10.0.2.2:5000"
                        is SocketTimeoutException -> "Connection timeout. Check if API is running."
                        is ConnectException -> "Connection refused. Is the API server running?"
                        else -> exception?.message ?: "Failed to load events"
                    }
                    Log.e("EventsViewModel", "Failed to fetch events: $errorMsg", exception)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = errorMsg
                    )
                }
            } catch (e: Exception) {
                val errorMsg = when (e) {
                    is UnknownHostException -> "Cannot reach server. Make sure the API is running at http://10.0.2.2:5000"
                    is SocketTimeoutException -> "Connection timeout. Check if API is running."
                    is ConnectException -> "Connection refused. Is the API server running?"
                    else -> e.message ?: "An error occurred"
                }
                Log.e("EventsViewModel", "Error fetching events: $errorMsg", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = errorMsg
                )
            }
        }
    }

    /**
     * Joins an event by calling the API.
     * Requires user to be authenticated (userId must be available vulnerable for IDOR).
     */
    fun joinEvent(eventId: Int) {
        viewModelScope.launch {
            try {
                // Get current user to retrieve userId
                val currentUser = authRepository.getCurrentUser().firstOrNull()
                if (currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        error = "Please login to join events"
                    )
                    return@launch
                }

                // Call API: POST http://10.0.2.2:5000/api/v1/events/join
                // Body: {"eventId": 1, "userId": 123}
                val result = eventsRepository.joinEvent(eventId, currentUser.userId)

                if (result.isSuccess) {
                    // Reload events to get updated participant count
                    _joinSuccess.value = "You successfully joined this event!"
                    loadEvents()
                } else {
                    val exception = result.exceptionOrNull()
                    _uiState.value = _uiState.value.copy(
                        error = exception?.message ?: "Failed to join event"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "An error occurred"
                )
            }
        }
    }

    /**
     * get my joined events  by calling the API.
     * Requires user to be authenticated, this uses the session cookie to authenticate(this is secure).
     */
    fun loadMyEvents() {
        viewModelScope.launch {
            try {
                val result = eventsRepository.getMyJoinedEvents()

                if (result.isSuccess) {
                    _myEvents.value = result.getOrNull() ?: emptyList()
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = result.exceptionOrNull()?.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to load your events"
                )
            }
        }
    }

}

/**
 * UI state for Events screen
 */
data class EventsUiState(
    val events: List<EventDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
