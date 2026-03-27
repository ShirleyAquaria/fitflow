package com.lobster.fitflow.data

import com.lobster.fitflow.data.model.MediaType
import com.lobster.fitflow.data.model.Routine
import com.lobster.fitflow.data.model.Session
import com.lobster.fitflow.data.model.SessionType

object MockData {
    
    /**
     * Mock routines - these will be built into the app
     * In production, these would come from the console
     */
    val routines = listOf(
        Routine(
            id = "energy-boost-hiit",
            name = "Energy Boost HIIT",
            description = "A high-octane sequence designed to spike your heart rate and ignite metabolic fire.",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            coverMediaPath = null, // Would be populated by console
            sessions = listOf(
                Session(
                    id = "s1",
                    type = SessionType.MOVEMENT,
                    name = "Squat Jumps",
                    duration = 45,
                    restAfter = 15,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Squat Jumps",
                    order = 0
                ),
                Session(
                    id = "s2",
                    type = SessionType.REST,
                    name = "Active Rest",
                    duration = 15,
                    restAfter = 0,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Rest",
                    order = 1
                ),
                Session(
                    id = "s3",
                    type = SessionType.MOVEMENT,
                    name = "Burpees",
                    duration = 45,
                    restAfter = 15,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Burpees",
                    order = 2
                ),
                Session(
                    id = "s4",
                    type = SessionType.REST,
                    name = "Active Rest",
                    duration = 15,
                    restAfter = 0,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Rest",
                    order = 3
                ),
                Session(
                    id = "s5",
                    type = SessionType.MOVEMENT,
                    name = "Mountain Climbers",
                    duration = 45,
                    restAfter = 30,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Mountain Climbers",
                    order = 4
                ),
                Session(
                    id = "s6",
                    type = SessionType.REST,
                    name = "Active Rest",
                    duration = 30,
                    restAfter = 0,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Rest",
                    order = 5
                ),
                Session(
                    id = "s7",
                    type = SessionType.MOVEMENT,
                    name = "High Knees",
                    duration = 45,
                    restAfter = 15,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "High Knees",
                    order = 6
                ),
                Session(
                    id = "s8",
                    type = SessionType.REST,
                    name = "Active Rest",
                    duration = 15,
                    restAfter = 0,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Rest",
                    order = 7
                ),
                Session(
                    id = "s9",
                    type = SessionType.MOVEMENT,
                    name = "Jumping Lunges",
                    duration = 45,
                    restAfter = 0,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Jumping Lunges",
                    order = 8
                )
            )
        ),
        
        Routine(
            id = "morning-yoga-flow",
            name = "Morning Yoga Flow",
            description = "Start your day with mindful movement and gentle stretches.",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            coverMediaPath = null,
            sessions = listOf(
                Session(
                    id = "s1",
                    type = SessionType.MOVEMENT,
                    name = "Sun Salutation A",
                    duration = 60,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Sun Salutation A",
                    order = 0
                ),
                Session(
                    id = "s2",
                    type = SessionType.MOVEMENT,
                    name = "Downward Dog",
                    duration = 45,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Downward Dog",
                    order = 1
                ),
                Session(
                    id = "s3",
                    type = SessionType.MOVEMENT,
                    name = "Warrior I Flow",
                    duration = 60,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Warrior I Flow",
                    order = 2
                ),
                Session(
                    id = "s4",
                    type = SessionType.MOVEMENT,
                    name = "Child's Pose",
                    duration = 45,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Child's Pose",
                    order = 3
                ),
                Session(
                    id = "s5",
                    type = SessionType.MOVEMENT,
                    name = "Seated Forward Fold",
                    duration = 60,
                    restAfter = 0,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Seated Forward Fold",
                    order = 4
                )
            )
        ),
        
        Routine(
            id = "butt-shaping",
            name = "Butt Shaping",
            description = "Target and tone your glutes with this focused lower body workout.",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            coverMediaPath = null,
            sessions = listOf(
                Session(
                    id = "s1",
                    type = SessionType.MOVEMENT,
                    name = "Glute Bridges",
                    duration = 45,
                    restAfter = 15,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Glute Bridges",
                    order = 0
                ),
                Session(
                    id = "s2",
                    type = SessionType.MOVEMENT,
                    name = "Fire Hydrants",
                    duration = 45,
                    restAfter = 15,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Fire Hydrants",
                    order = 1
                ),
                Session(
                    id = "s3",
                    type = SessionType.MOVEMENT,
                    name = "Donkey Kicks",
                    duration = 45,
                    restAfter = 15,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Donkey Kicks",
                    order = 2
                ),
                Session(
                    id = "s4",
                    type = SessionType.MOVEMENT,
                    name = "Curtsy Lunges",
                    duration = 45,
                    restAfter = 15,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Curtsy Lunges",
                    order = 3
                ),
                Session(
                    id = "s5",
                    type = SessionType.MOVEMENT,
                    name = "Sumo Squats",
                    duration = 45,
                    restAfter = 0,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Sumo Squats",
                    order = 4
                )
            )
        ),
        
        Routine(
            id = "stretch-recovery",
            name = "Stretch & Recovery",
            description = "Gentle stretches to aid recovery and improve flexibility.",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            coverMediaPath = null,
            sessions = listOf(
                Session(
                    id = "s1",
                    type = SessionType.MOVEMENT,
                    name = "Neck Rolls",
                    duration = 30,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Neck Rolls",
                    order = 0
                ),
                Session(
                    id = "s2",
                    type = SessionType.MOVEMENT,
                    name = "Shoulder Stretch",
                    duration = 30,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Shoulder Stretch",
                    order = 1
                ),
                Session(
                    id = "s3",
                    type = SessionType.MOVEMENT,
                    name = "Hamstring Stretch",
                    duration = 45,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Hamstring Stretch",
                    order = 2
                ),
                Session(
                    id = "s4",
                    type = SessionType.MOVEMENT,
                    name = "Hip Flexor Stretch",
                    duration = 45,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Hip Flexor Stretch",
                    order = 3
                ),
                Session(
                    id = "s5",
                    type = SessionType.MOVEMENT,
                    name = "Pigeon Pose",
                    duration = 60,
                    restAfter = 0,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Pigeon Pose",
                    order = 4
                )
            )
        ),
        
        Routine(
            id = "arch-strengthening",
            name = "Arch Strengthening",
            description = "Build core stability and strengthen your foot arches.",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            coverMediaPath = null,
            sessions = listOf(
                Session(
                    id = "s1",
                    type = SessionType.MOVEMENT,
                    name = "Toe Curls",
                    duration = 30,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Toe Curls",
                    order = 0
                ),
                Session(
                    id = "s2",
                    type = SessionType.MOVEMENT,
                    name = "Heel Raises",
                    duration = 45,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Heel Raises",
                    order = 1
                ),
                Session(
                    id = "s3",
                    type = SessionType.MOVEMENT,
                    name = "Single Leg Balance",
                    duration = 30,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Single Leg Balance",
                    order = 2
                ),
                Session(
                    id = "s4",
                    type = SessionType.MOVEMENT,
                    name = "Tibialis Raises",
                    duration = 30,
                    restAfter = 10,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Tibialis Raises",
                    order = 3
                ),
                Session(
                    id = "s5",
                    type = SessionType.MOVEMENT,
                    name = "Short Foot Exercise",
                    duration = 30,
                    restAfter = 0,
                    mediaPath = null,
                    mediaType = null,
                    audioLabel = "Short Foot Exercise",
                    order = 4
                )
            )
        )
    )
}
