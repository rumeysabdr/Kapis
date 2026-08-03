package com.rumeysa.kapis.feature.plan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.google.firebase.auth.FirebaseAuth
import com.rumeysa.kapis.core.navigation.RoomRoute
import com.rumeysa.kapis.data.model.EventParticipant
import com.rumeysa.kapis.domain.usecase.plan.GetEventDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoomViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEventDetailUseCase: GetEventDetailUseCase,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    var isLoading by mutableStateOf(true)
        private set

    var eventTitle by mutableStateOf("")
        private set

    var eventStatus by mutableStateOf("WAITING")
        private set

    var participants by mutableStateOf<List<EventParticipant>>(emptyList())
        private set

    val eventId: String

    val isOrganizer: Boolean
        get() = organizerId == firebaseAuth.currentUser?.uid

    private var organizerId: String = ""

    init {
        val route: RoomRoute = savedStateHandle.toRoute()
        eventId = route.eventId
        loadEventDetail()
    }

    private fun loadEventDetail() {
        viewModelScope.launch {
            isLoading = true
            val result = getEventDetailUseCase(eventId)
            isLoading = false

            result.onSuccess { detail ->
                eventTitle = detail.event.title
                eventStatus = detail.event.status
                organizerId = detail.event.organizerId
                participants = detail.participants
                android.util.Log.d("KAPIS_ROOM", "organizerId=$organizerId, currentUser=${firebaseAuth.currentUser?.uid}, isOrganizer=$isOrganizer")

            }
        }
    }
}