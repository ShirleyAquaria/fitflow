package com.lobster.fitflow.util

import android.content.Context
import com.lobster.fitflow.data.model.MediaType
import com.lobster.fitflow.data.model.Routine
import com.lobster.fitflow.data.model.RoutineImportResult
import com.lobster.fitflow.data.model.Session
import com.lobster.fitflow.data.model.SessionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipFile

/**
 * Handles importing .routine files (ZIP format)
 * 
 * Format:
 * my-routine.routine (ZIP)
 * ├── manifest.json
 * └── media/
 *     ├── image1.png
 *     └── demo.gif
 */
class RoutineImporter(private val context: Context) {
    
    /**
     * Import a .routine file
     * @param zipFile The .routine file to import
     * @return RoutineImportResult with success/failure and routine data
     */
    suspend fun importRoutine(zipFile: File): RoutineImportResult = withContext(Dispatchers.IO) {
        try {
            // Create app's internal directory for this routine
            val routinesDir = File(context.filesDir, "routines")
            if (!routinesDir.exists()) {
                routinesDir.mkdirs()
            }
            
            // Read manifest first so routine ID stays stable across re-imports/updates
            val manifestText = ZipFile(zipFile).use { zip ->
                val manifestEntry = zip.getEntry("manifest.json")
                    ?: return@withContext RoutineImportResult(
                        success = false,
                        error = "manifest.json not found in .routine file"
                    )
                zip.getInputStream(manifestEntry).bufferedReader().use { it.readText() }
            }
            val manifestJson = JSONObject(manifestText)
            val routineJson = manifestJson.getJSONObject("routine")
            val routineId = routineJson.getString("id")

            // Re-import/update replaces the existing routine folder for the same ID
            val routineDir = File(routinesDir, routineId)
            if (routineDir.exists()) {
                routineDir.deleteRecursively()
            }
            routineDir.mkdirs()
            
            // Extract ZIP
            ZipFile(zipFile).use { zip ->
                zip.entries().asSequence().forEach { entry ->
                    val outputFile = File(routineDir, entry.name)
                    
                    if (entry.isDirectory) {
                        outputFile.mkdirs()
                    } else {
                        outputFile.parentFile?.mkdirs()
                        zip.getInputStream(entry).use { input ->
                            outputFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                    }
                }
            }
            
            // Parse manifest.json
            val manifestFile = File(routineDir, "manifest.json")
            if (!manifestFile.exists()) {
                return@withContext RoutineImportResult(
                    success = false,
                    error = "manifest.json not found in .routine file"
                )
            }
            
            val manifestJsonFromDisk = JSONObject(manifestFile.readText())
            val routineJsonFromDisk = manifestJsonFromDisk.getJSONObject("routine")
            
            // Parse routine
            val routine = parseRoutine(routineJsonFromDisk, routineDir)
            
            RoutineImportResult(
                success = true,
                routine = routine
            )
            
        } catch (e: Exception) {
            RoutineImportResult(
                success = false,
                error = "Failed to import routine: ${e.message}"
            )
        }
    }
    
    /**
     * Parse routine from JSON
     */
    private fun parseRoutine(routineJson: JSONObject, routineDir: File): Routine {
        val sessionsJson = routineJson.getJSONArray("sessions")
        val sessions = mutableListOf<Session>()
        
        for (i in 0 until sessionsJson.length()) {
            val sessionJson = sessionsJson.getJSONObject(i)
            val session = parseSession(sessionJson, i)
            sessions.add(session)
        }
        
        return Routine(
            id = routineJson.getString("id"),
            name = routineJson.getString("name"),
            description = routineJson.optString("description", ""),
            createdAt = routineJson.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = routineJson.optLong("updatedAt", System.currentTimeMillis()),
            sessions = sessions,
            coverMediaPath = routineJson.optString("coverMediaPath", null)
        )
    }
    
    /**
     * Parse session from JSON
     */
    private fun parseSession(sessionJson: JSONObject, order: Int): Session {
        val typeStr = sessionJson.getString("type")
        val type = when (typeStr.lowercase()) {
            "movement" -> SessionType.MOVEMENT
            "rest" -> SessionType.REST
            else -> SessionType.MOVEMENT
        }
        
        val mediaTypeStr = sessionJson.optString("mediaType", null)
        val mediaType = when (mediaTypeStr?.lowercase()) {
            "image" -> MediaType.IMAGE
            "gif" -> MediaType.GIF
            "video" -> MediaType.VIDEO
            else -> null
        }
        
        return Session(
            id = sessionJson.optString("id", java.util.UUID.randomUUID().toString()),
            type = type,
            name = sessionJson.getString("name"),
            duration = if (sessionJson.has("duration") && !sessionJson.isNull("duration")) 
                sessionJson.getInt("duration") else null,
            restAfter = sessionJson.optInt("restAfter", 0),
            mediaPath = sessionJson.optString("mediaPath", null),
            mediaType = mediaType,
            audioLabel = sessionJson.optString("audioLabel", sessionJson.getString("name")),
            order = order
        )
    }
}
