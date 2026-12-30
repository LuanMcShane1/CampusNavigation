package com.example.campusnavigation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusnavigation.data.CampusSpots
import com.example.campusnavigation.data.FirebaseRepository
import com.example.campusnavigation.data.Position
import com.example.campusnavigation.data.SpotReview
import com.example.campusnavigation.data.UserProfile
import com.example.campusnavigation.data.withRatings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    data object LoggedOut : AuthState()
    data class LoggedIn(val uid: String) : AuthState()
}

class MainViewModel(
    private val repo: FirebaseRepository = FirebaseRepository()
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.LoggedOut)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _spots = MutableStateFlow(CampusSpots)
    val spots = _spots.asStateFlow()

    private val _reviews = MutableStateFlow<Map<String, List<SpotReview>>>(emptyMap())
    val reviews = _reviews.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites = _favorites.asStateFlow()

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile = _profile.asStateFlow()

    private val _position = MutableStateFlow<Position?>(null)
    val position = _position.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        repo.currentUser()?.let { onSignedIn(it.uid) }
    }

    fun clearError() {
        _error.value = null
    }

    /* ---------- Account ---------- */

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isEmpty()) {
            _error.value = "Enter your email and password."
            return
        }
        authenticate { repo.signIn(email.trim(), password).uid }
    }

    fun signUp(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isEmpty()) {
            _error.value = "Fill in your name, email and password."
            return
        }
        authenticate { repo.signUp(email.trim(), password, name.trim()).uid }
    }

    fun signOut() {
        repo.signOut()
        _favorites.value = emptySet()
        _profile.value = null
        _authState.value = AuthState.LoggedOut
    }

    private fun authenticate(getUid: suspend () -> String) {
        if (_busy.value) return
        _busy.value = true
        attempt(onDone = { _busy.value = false }) { onSignedIn(getUid()) }
    }

    private fun onSignedIn(uid: String) {
        _authState.value = AuthState.LoggedIn(uid)
        attempt { _profile.value = repo.fetchUserProfile(uid) }
        attempt { _favorites.value = repo.fetchFavorites(uid) }
        attempt { loadReviews() }
    }

    /* ---------- Study spots ---------- */

    fun submitReview(spotId: String, comment: String, rating: Int) = withUser { uid ->
        repo.submitReview(spotId, uid, comment, rating)
        loadReviews()
    }

    fun toggleFavorite(spotId: String) = withUser { uid ->
        val favorite = spotId !in _favorites.value
        repo.setFavorite(uid, spotId, favorite)
        _favorites.value = if (favorite) _favorites.value + spotId else _favorites.value - spotId
    }

    fun setPosition(position: Position?) {
        _position.value = position
        if (position == null) _error.value = "Couldn't find your location, so the list is sorted by name."
    }

    private suspend fun loadReviews() {
        val reviews = repo.fetchReviews()
        _reviews.value = reviews
        _spots.value = CampusSpots.withRatings(reviews)
    }

    private fun withUser(block: suspend (String) -> Unit) {
        val user = _authState.value as? AuthState.LoggedIn ?: return
        attempt { block(user.uid) }
    }

    /** Runs a Firebase call and shows a message if it fails, instead of crashing. */
    private fun attempt(onDone: () -> Unit = {}, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                _error.value = null
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Something went wrong. Check your connection and try again."
            } finally {
                onDone()
            }
        }
    }
}
