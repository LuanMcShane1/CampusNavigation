package com.example.campusnavigation.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

/** All Firebase calls. Each one throws if it fails, and MainViewModel turns that into a message. */
class FirebaseRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    db: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    private val reviewsRef = db.reference.child("reviews")
    private val usersRef = db.reference.child("users")

    fun currentUser(): FirebaseUser? = auth.currentUser

    suspend fun signIn(email: String, password: String): FirebaseUser =
        checkNotNull(auth.signInWithEmailAndPassword(email, password).await().user)

    suspend fun signUp(email: String, password: String, name: String): FirebaseUser {
        val user = checkNotNull(auth.createUserWithEmailAndPassword(email, password).await().user)
        usersRef.child(user.uid).setValue(UserProfile(uid = user.uid, email = email, name = name)).await()
        return user
    }

    fun signOut() = auth.signOut()

    suspend fun fetchUserProfile(uid: String): UserProfile? =
        usersRef.child(uid).get().await().getValue(UserProfile::class.java)

    /** Every review, newest first, grouped by study spot. */
    suspend fun fetchReviews(): Map<String, List<SpotReview>> =
        reviewsRef.get().await().children.associate { spot ->
            spot.key.orEmpty() to spot.children
                .mapNotNull { it.getValue(SpotReview::class.java)?.copy(userId = it.key.orEmpty()) }
                .sortedByDescending { it.createdAt }
        }

    /** One review per person per spot. Sending another replaces the first. */
    suspend fun submitReview(spotId: String, uid: String, comment: String, rating: Int) {
        val review = SpotReview(uid, comment, rating.coerceIn(1, 5), System.currentTimeMillis())
        reviewsRef.child(spotId).child(uid).setValue(review).await()
    }

    suspend fun setFavorite(uid: String, spotId: String, favorite: Boolean) {
        usersRef.child(uid).child("favorites").child(spotId).setValue(if (favorite) true else null).await()
    }

    suspend fun fetchFavorites(uid: String): Set<String> =
        usersRef.child(uid).child("favorites").get().await().children.mapNotNull { it.key }.toSet()
}
