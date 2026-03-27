package com.lobster.fitflow.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Session types: movement or rest
 */
enum class SessionType {
    MOVEMENT,
    REST
}

/**
 * Represents a single session in a routine (either a movement or rest period)
 */
data class Session(
    val id: String = UUID.randomUUID().toString(),
    val type: SessionType,
    val name: String,
    val duration: Int?, // in seconds, null = no timer (manual skip)
    val restAfter: Int, // rest period after this session (in seconds)
    val mediaPath: String?, // relative path to media file
    val mediaType: MediaType?,
    val audioLabel: String, // text for TTS
    val order: Int
)

/**
 * Media types supported
 */
enum class MediaType {
    IMAGE,
    GIF,
    VIDEO
}

/**
 * A complete fitness routine containing multiple sessions
 */
data class Routine(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val sessions: List<Session>,
    val coverMediaPath: String? = null // optional cover image for the routine
)

/**
 * Routine import result
 */
data class RoutineImportResult(
    val success: Boolean,
    val routine: Routine? = null,
    val error: String? = null
)
