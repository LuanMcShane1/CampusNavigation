package com.example.campusnavigation

import com.example.campusnavigation.data.CampusSpots
import com.example.campusnavigation.data.Position
import com.example.campusnavigation.data.SpotReview
import com.example.campusnavigation.data.SpotSort
import com.example.campusnavigation.data.distanceFrom
import com.example.campusnavigation.data.filterAndSort
import com.example.campusnavigation.data.formatDistance
import com.example.campusnavigation.data.recommended
import com.example.campusnavigation.data.withRatings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpotListTest {
    private val reviews = mapOf(
        "classroom" to listOf(SpotReview(rating = 4), SpotReview(rating = 5)),
        "timberquay" to listOf(SpotReview(rating = 3)),
        "student_union" to listOf(SpotReview(rating = 5))
    )
    private val rated = CampusSpots.withRatings(reviews)

    @Test
    fun ids_are_unique() {
        assertEquals(CampusSpots.size, CampusSpots.map { it.id }.toSet().size)
    }

    @Test
    fun ratings_are_averaged_from_reviews() {
        val classroom = rated.first { it.id == "classroom" }
        assertEquals(4.5, classroom.ratingAvg, 0.001)
        assertEquals(2, classroom.ratingCount)
        assertEquals("No ratings yet", rated.first { it.id == "quiet_library" }.ratingText)
    }

    @Test
    fun recommends_only_quiet_rated_spots_best_first() {
        assertEquals(listOf("classroom", "timberquay"), rated.recommended().map { it.id })
        assertTrue(CampusSpots.recommended().isEmpty())
    }

    @Test
    fun filters_by_noise_and_favourites() {
        val result = rated.filterAndSort("Quiet", setOf("classroom", "student_union"), SpotSort.Name, null)
        assertEquals(listOf("classroom"), result.map { it.id })
    }

    @Test
    fun sorts_by_distance_from_the_user() {
        val atTimberquay = Position(55.0058647, -7.3203381)
        val result = rated.filterAndSort(null, null, SpotSort.Distance, atTimberquay)
        assertEquals(listOf("timberquay", "student_union"), result.take(2).map { it.id })
    }

    @Test
    fun falls_back_to_name_when_location_is_unknown() {
        val result = rated.filterAndSort(null, null, SpotSort.Distance, null)
        assertEquals(rated.map { it.name }.sorted(), result.map { it.name })
    }

    @Test
    fun measures_distance_in_metres() {
        // One degree of latitude is about 111 km
        val spot = CampusSpots.first().copy(latitude = 56.0, longitude = -7.0)
        assertEquals(111_195.0, spot.distanceFrom(Position(55.0, -7.0)), 100.0)
        assertEquals("150 m", formatDistance(152.0))
        assertEquals("1.5 km", formatDistance(1520.0))
    }
}
