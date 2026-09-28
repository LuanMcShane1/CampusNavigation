package com.example.campusnavigation.data

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class FirebaseRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance()
) {

    private val root: DatabaseReference = db.reference
    private val spotsRef: DatabaseReference = root.child("study_spots")
    private val usersRef: DatabaseReference = root.child("users")

    fun currentUser(): FirebaseUser? = auth.currentUser

    suspend fun signIn(email: String, password: String): Result<FirebaseUser> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await().user
            ?: error("Login failed")
    }

    suspend fun signUp(email: String, password: String, name: String): Result<FirebaseUser> = runCatching {
        val user = auth.createUserWithEmailAndPassword(email, password).await().user
            ?: error("Sign up failed")
        usersRef.child(user.uid).setValue(UserProfile(uid = user.uid, email = email, name = name)).await()
        user
    }

    fun signOut() = auth.signOut()

    suspend fun fetchUserProfile(uid: String): UserProfile? {
        val snap = usersRef.child(uid).get().await()
        return snap.getValue(UserProfile::class.java)
    }

    suspend fun fetchSpots(): List<StudySpot> {
        val snap = spotsRef.get().await()
        val out = mutableListOf<StudySpot>()
        for (child in snap.children) {
            val spot = child.getValue(StudySpot::class.java)
            if (spot != null) out += spot.copy(id = child.key ?: spot.id)
        }
        return out
    }

    suspend fun fetchSpot(spotId: String): StudySpot? {
        val snap = spotsRef.child(spotId).get().await()
        val spot = snap.getValue(StudySpot::class.java)
        return spot?.copy(id = spotId)
    }

    suspend fun fetchReviews(spotId: String): List<SpotReview> {
        val snap = spotsRef.child(spotId).child("reviews").get().await()
        val out = mutableListOf<SpotReview>()
        for (child in snap.children) {
            val review = child.getValue(SpotReview::class.java)
            if (review != null) out += review.copy(userId = child.key ?: review.userId)
        }
        return out.sortedByDescending { it.createdAt }
    }

    suspend fun submitReview(spotId: String, uid: String, comment: String, rating: Int) {
        val review = SpotReview(
            userId = uid,
            comment = comment,
            rating = rating.coerceIn(1, 5),
            createdAt = System.currentTimeMillis()
        )
        // write review
        spotsRef.child(spotId).child("reviews").child(uid).setValue(review).await()

        // recompute rating
        val reviews = fetchReviews(spotId)
        val avg = if (reviews.isNotEmpty()) reviews.map { it.rating }.average() else 0.0
        val count = reviews.size
        val updates = mapOf(
            "ratingAvg" to avg,
            "ratingCount" to count
        )
        spotsRef.child(spotId).updateChildren(updates).await()
    }

    suspend fun toggleFavorite(uid: String, spotId: String, makeFavorite: Boolean) {
        val favRef = usersRef.child(uid).child("favorites").child(spotId)
        if (makeFavorite) favRef.setValue(true).await() else favRef.removeValue().await()
    }

    suspend fun fetchFavorites(uid: String): Set<String> {
        val snap = usersRef.child(uid).child("favorites").get().await()
        val out = mutableSetOf<String>()
        for (child in snap.children) {
            if (child.getValue(Boolean::class.java) == true) out += (child.key ?: "")
        }
        return out
    }

    suspend fun ensureSeedData() {
        val existing = spotsRef.limitToFirst(1).get().await()
        if (existing.exists()) return

        // Made-up study spots (edit coordinates to match your campus)
        val seed = listOf(
            StudySpot(
                name = "Belfast Campus Library Quiet Zone",
                noiseLevel = "Quiet",
                capacity = 30,
                openingHours = "08:00 - 22:00",
                latitude = 54.5843,
                longitude = -5.9360
            ),
            StudySpot(
                name = "Student Hub Café Seating",
                noiseLevel = "Moderate",
                capacity = 40,
                openingHours = "08:00 - 18:00",
                latitude = 54.5838,
                longitude = -5.9352
            ),
            StudySpot(
                name = "B-Block Atrium Tables",
                noiseLevel = "Loud",
                capacity = 25,
                openingHours = "09:00 - 17:00",
                latitude = 54.5848,
                longitude = -5.9356
            ),
            StudySpot(
                name = "York Street Study Pods",
                noiseLevel = "Quiet",
                capacity = 12,
                openingHours = "08:00 - 20:00",
                latitude = 54.5854,
                longitude = -5.9371
            ),
            StudySpot(
                name = "Engineering Building Collaboration Area",
                noiseLevel = "Moderate",
                capacity = 20,
                openingHours = "09:00 - 18:00",
                latitude = 54.5849,
                longitude = -5.9367
            )
        )

        for ((idx, spot) in seed.withIndex()) {
            val id = "spot_${idx + 1}"
            spotsRef.child(id).setValue(spot).await()
        }
    }

    private suspend fun <T> Task<T>.await(): T = this.await()
}
