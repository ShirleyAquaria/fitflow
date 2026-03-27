package com.lobster.fitflow.data.local

import androidx.room.*
import com.lobster.fitflow.data.model.MediaType
import com.lobster.fitflow.data.model.Routine
import com.lobster.fitflow.data.model.Session
import com.lobster.fitflow.data.model.SessionType
import kotlinx.coroutines.flow.Flow

/**
 * Entity for Routine table
 */
@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val createdAt: Long,
    val updatedAt: Long,
    val coverMediaPath: String?
)

/**
 * Entity for Session table
 */
@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("routineId")]
)
data class SessionEntity(
    @PrimaryKey
    val id: String,
    val routineId: String,
    val type: SessionType,
    val name: String,
    val duration: Int?,
    val restAfter: Int,
    val mediaPath: String?,
    val mediaType: MediaType?,
    val audioLabel: String,
    val order: Int
)

/**
 * DAO for routines and sessions
 */
@Dao
interface FitFlowDao {
    
    // Routines
    @Query("SELECT * FROM routines ORDER BY createdAt DESC")
    fun getAllRoutines(): Flow<List<RoutineEntity>>
    
    @Query("SELECT * FROM routines WHERE id = :routineId")
    suspend fun getRoutineById(routineId: String): RoutineEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity): Long
    
    @Delete
    suspend fun deleteRoutine(routine: RoutineEntity)
    
    @Update
    suspend fun updateRoutine(routine: RoutineEntity)
    
    // Sessions
    @Query("SELECT * FROM sessions WHERE routineId = :routineId ORDER BY `order` ASC")
    suspend fun getSessionsForRoutine(routineId: String): List<SessionEntity>
    
    @Query("SELECT * FROM sessions WHERE routineId = :routineId ORDER BY `order` ASC")
    fun getSessionsFlow(routineId: String): Flow<List<SessionEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<SessionEntity>)
    
    @Query("DELETE FROM sessions WHERE routineId = :routineId")
    suspend fun deleteSessionsForRoutine(routineId: String)
}

/**
 * Convert RoutineEntity + sessions to domain Routine
 */
fun RoutineEntity.toRoutine(sessions: List<SessionEntity>): Routine {
    return Routine(
        id = id,
        name = name,
        description = description,
        createdAt = createdAt,
        updatedAt = updatedAt,
        coverMediaPath = coverMediaPath,
        sessions = sessions.map { it.toSession() }
    )
}

/**
 * Convert SessionEntity to domain Session
 */
fun SessionEntity.toSession(): Session {
    return Session(
        id = id,
        type = type,
        name = name,
        duration = duration,
        restAfter = restAfter,
        mediaPath = mediaPath,
        mediaType = mediaType,
        audioLabel = audioLabel,
        order = order
    )
}

/**
 * Convert domain Routine to RoutineEntity + SessionEntities
 */
fun Routine.toEntities(): Pair<RoutineEntity, List<SessionEntity>> {
    val routineEntity = RoutineEntity(
        id = id,
        name = name,
        description = description,
        createdAt = createdAt,
        updatedAt = updatedAt,
        coverMediaPath = coverMediaPath
    )
    
    val sessionEntities = sessions.map { session ->
        SessionEntity(
            id = session.id,
            routineId = id,
            type = session.type,
            name = session.name,
            duration = session.duration,
            restAfter = session.restAfter,
            mediaPath = session.mediaPath,
            mediaType = session.mediaType,
            audioLabel = session.audioLabel,
            order = session.order
        )
    }
    
    return routineEntity to sessionEntities
}
