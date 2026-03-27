package com.lobster.fitflow.data

import com.lobster.fitflow.data.local.FitFlowDao
import com.lobster.fitflow.data.local.toEntities
import com.lobster.fitflow.data.local.toRoutine
import com.lobster.fitflow.data.model.Routine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoutineRepository(private val dao: FitFlowDao) {
    
    /**
     * Get all routines as a Flow
     */
    val allRoutines: Flow<List<Routine>> = dao.getAllRoutines().map { routineEntities ->
        routineEntities.map { entity ->
            val sessions = dao.getSessionsForRoutine(entity.id)
            entity.toRoutine(sessions)
        }
    }
    
    /**
     * Get a single routine by ID
     */
    suspend fun getRoutine(routineId: String): Routine? {
        val entity = dao.getRoutineById(routineId) ?: return null
        val sessions = dao.getSessionsForRoutine(routineId)
        return entity.toRoutine(sessions)
    }
    
    /**
     * Insert a routine with its sessions
     */
    suspend fun insertRoutine(routine: Routine) {
        val (routineEntity, sessionEntities) = routine.toEntities()
        dao.insertRoutine(routineEntity)
        dao.insertSessions(sessionEntities)
    }
    
    /**
     * Delete a routine
     */
    suspend fun deleteRoutine(routine: Routine) {
        val entity = dao.getRoutineById(routine.id) ?: return
        dao.deleteRoutine(entity)
    }
    
    /**
     * Update a routine
     */
    suspend fun updateRoutine(routine: Routine) {
        val (routineEntity, sessionEntities) = routine.toEntities()
        dao.updateRoutine(routineEntity)
        dao.deleteSessionsForRoutine(routine.id)
        dao.insertSessions(sessionEntities)
    }
}
