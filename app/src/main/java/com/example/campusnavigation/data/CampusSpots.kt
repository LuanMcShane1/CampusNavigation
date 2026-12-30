package com.example.campusnavigation.data

/** The study spots on the Magee campus. Used by both the list and the map. */
val CampusSpots = listOf(
    StudySpot(
        id = "group_study_rooms",
        name = "Group Study Rooms",
        noiseLevel = "Moderate",
        capacity = 20,
        openingHours = "8am – 10pm",
        latitude = 55.0051796,
        longitude = -7.3237423
    ),
    StudySpot(
        id = "quiet_library",
        name = "Quiet Library",
        noiseLevel = "Quiet",
        capacity = 30,
        openingHours = "6am – 10pm",
        latitude = 55.0056440,
        longitude = -7.3241429
    ),
    StudySpot(
        id = "classroom",
        name = "Classroom",
        noiseLevel = "Quiet",
        capacity = 15,
        openingHours = "3pm – 8pm",
        latitude = 55.0068810,
        longitude = -7.3237422
    ),
    StudySpot(
        id = "student_union",
        name = "Student Union",
        noiseLevel = "Loud",
        capacity = 40,
        openingHours = "9am – 6pm",
        latitude = 55.0061954,
        longitude = -7.3227072
    ),
    StudySpot(
        id = "timberquay",
        name = "Timberquay",
        noiseLevel = "Quiet",
        capacity = 10,
        openingHours = "9am – 5pm",
        latitude = 55.0058647,
        longitude = -7.3203381
    )
)
