package com.rumeysa.kapis.feature.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.rumeysa.kapis.data.model.Event
import com.rumeysa.kapis.domain.usecase.home.GetMyEventsUseCase
import com.rumeysa.kapis.domain.usecase.user.GetUserProfileUseCase
import com.rumeysa.kapis.domain.usecase.home.GetTrendingVenuesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.rumeysa.kapis.data.model.Venue
import com.rumeysa.kapis.domain.usecase.home.DeleteEventUseCase

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getMyEventsUseCase: GetMyEventsUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getTrendingVenuesUseCase: GetTrendingVenuesUseCase,
    private val deleteEventUseCase: DeleteEventUseCase,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var myEvents by mutableStateOf<List<Event>>(emptyList())
        private set

    var userName by mutableStateOf("")
        private set

    var userLocation by mutableStateOf("")
        private set

    var trendingVenues by mutableStateOf<List<Venue>>(emptyList())
        private set

    init {
        loadUserInfo()
        loadEvents()
        loadTrendingVenues()
    }

    private fun loadUserInfo() {
        val uid = firebaseAuth.currentUser?.uid ?: return

        viewModelScope.launch {
            val result = getUserProfileUseCase(uid)
            result.onSuccess { user ->
                userName = user.name.ifBlank { "Kullanıcı" }
                userLocation = if (user.district.isNotBlank() && user.city.isNotBlank()) {
                    "${user.district}, ${user.city}"
                } else {
                    ""
                }
            }
        }
    }

    private fun loadEvents() {
        val userId = firebaseAuth.currentUser?.uid ?: return

        viewModelScope.launch {
            isLoading = true
            val result = getMyEventsUseCase(userId)
            isLoading = false

            result.onSuccess { events ->
                myEvents = events
            }
        }
    }

    private fun loadTrendingVenues() {
        viewModelScope.launch {
            val result = getTrendingVenuesUseCase()
            result.onSuccess { venues ->
                trendingVenues = venues
            }
        }
    }
    fun currentUserId(): String? = firebaseAuth.currentUser?.uid

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            deleteEventUseCase(eventId)
            // Silme başarılı olsun olmasın, listeyi tazeleyelim
            loadEvents()
        }
    }
}