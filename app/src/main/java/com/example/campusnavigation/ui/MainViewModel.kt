package com.example.campusnavigation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusnavigation.data.FirebaseRepository
import com.example.campusnavigation.data.SpotReview
import com.example.campusnavigation.data.StudySpot
import com.example.campusnavigation.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    data object Unknown : AuthState()
    data object LoggedOut : AuthState()
    data class LoggedIn(val uid: String) : AuthState()
}

class MainViewModel(
    private val repo: FirebaseRepository = FirebaseRepository()
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unknown)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _spots = MutableStateFlow<List<StudySpot>>(emptyList())
    val spots: StateFlow<List<StudySpot>> = _spots.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _selectedSpot = MutableStateFlow<StudySpot?>(null)
    val selectedSpot: StateFlow<StudySpot?> = _selectedSpot.asStateFlow()

    private val _reviews = MutableStateFlow<List<SpotReview>>(emptyList())
    val reviews: StateFlow<List<SpotReview>> = _reviews.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        val user = repo.currentUser()
        _authState.value =
            if (user == null) AuthState.LoggedOut
            else AuthState.LoggedIn(user.uid)

        // 🔑 Always load campus spots
        loadCampusSpots()

        if (user != null) refreshAll()
    }

    fun clearError() {
        _error.value = null
    }

    // ------------------------
    // AUTH (DEMO)
    // ------------------------

    fun signIn(email: String, password: String) {
        if (email == "student@ulster.ac.uk" && password == "password123") {
            _authState.value = AuthState.LoggedIn("demo-user")
            _error.value = null
        } else {
            _error.value = "Invalid email or password"
        }
    }

    fun signUp(email: String, password: String) {
        _authState.value = AuthState.LoggedIn("demo-user")
        _error.value = null
    }

    fun signOut() {
        _authState.value = AuthState.LoggedOut
    }

    // ------------------------
    // DATA
    // ------------------------

    private fun loadCampusSpots() {
        _spots.value = listOf(
            StudySpot(
                id = "1",
                name = "Group Study Rooms",
                noiseLevel = "Moderate",
                latitude = 55.0051796,
                longitude = -7.3237423,
                openingHours = "8am – 10pm",
                capacity = 20,
                ratingAvg = 4.2,
                ratingCount = 12
            ),
            StudySpot(
                id = "2",
                name = "Quiet Library",
                noiseLevel = "Quiet",
                latitude = 55.0056440,
                longitude = -7.3241429,
                openingHours = "6am – 10pm",
                capacity = 30,
                ratingAvg = 4.8,
                ratingCount = 25
            ),
            StudySpot(
                id = "3",
                name = "Classroom",
                noiseLevel = "Quiet",
                latitude = 55.0068810,
                longitude = -7.3237422,
                openingHours = "3pm – 8pm",
                capacity = 15,
                ratingAvg = 4.5,
                ratingCount = 9
            ),
            StudySpot(
                id = "4",
                name = "Student Union",
                noiseLevel = "Loud",
                latitude = 55.0061954,
                longitude = -7.3227072,
                openingHours = "9am – 6pm",
                capacity = 40,
                ratingAvg = 3.9,
                ratingCount = 18
            ),
            StudySpot(
                id = "5",
                name = "Timberquay",
                noiseLevel = "Quiet",
                latitude = 55.0058647,
                longitude = -7.3203381,
                openingHours = "9am – 5pm",
                capacity = 10,
                ratingAvg = 4.6,
                ratingCount = 7
            )
        )
    }

    fun refreshAll() {
        viewModelScope.launch {
            runCatching { repo.ensureSeedData() }
            val user = repo.currentUser() ?: return@launch
            _profile.value = repo.fetchUserProfile(user.uid)
            _favorites.value = repo.fetchFavorites(user.uid)

            // Only overwrite spots if Firebase returns data
            val remoteSpots = repo.fetchSpots()
            if (remoteSpots.isNotEmpty()) {
                _spots.value = remoteSpots
            }
        }
    }

    fun selectSpot(spotId: String) {
        viewModelScope.launch {
            _selectedSpot.value = repo.fetchSpot(spotId)
            _reviews.value = repo.fetchReviews(spotId)
        }
    }

    fun submitReview(spotId: String, comment: String, rating: Int) {
        viewModelScope.launch {
            val uid = repo.currentUser()?.uid ?: return@launch
            runCatching { repo.submitReview(spotId, uid, comment, rating) }
                .onSuccess {
                    _selectedSpot.value = repo.fetchSpot(spotId)
                    _reviews.value = repo.fetchReviews(spotId)
                }
                .onFailure { e ->
                    _error.value = e.message ?: "Failed to submit review"
                }
        }
    }

    fun toggleFavorite(spotId: String) {
        viewModelScope.launch {
            val uid = repo.currentUser()?.uid ?: return@launch
            val currently = _favorites.value.contains(spotId)
            runCatching { repo.toggleFavorite(uid, spotId, !currently) }
                .onSuccess { _favorites.value = repo.fetchFavorites(uid) }
                .onFailure { e ->
                    _error.value = e.message ?: "Failed to update favorites"
                }
        }
    }
}
