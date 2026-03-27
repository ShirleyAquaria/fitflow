package com.lobster.fitflow.ui.screens

import android.content.Context
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.lobster.fitflow.data.model.MediaType
import com.lobster.fitflow.data.model.Routine
import com.lobster.fitflow.data.model.Session
import com.lobster.fitflow.data.model.SessionType
import kotlinx.coroutines.delay
import java.io.File
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(routine: Routine, onBack: () -> Unit) {
    val context = LocalContext.current
    
    // TTS
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    
    DisposableEffect(Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
        
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }
    
    fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }
    
    // Workout state
    var currentSessionIndex by remember { mutableStateOf(0) }
    var isResting by remember { mutableStateOf(false) }
    var restTimeLeft by remember { mutableStateOf(0) }
    var workoutComplete by remember { mutableStateOf(false) }
    var sessionTimeLeft by remember { mutableStateOf<Int?>(null) }
    var isRunning by remember { mutableStateOf(false) }
    
    val currentSession = routine.sessions.getOrNull(currentSessionIndex)
    val allSessions = routine.sessions
    
    // Get media URI for current session
    val mediaUri = remember(currentSession, currentSessionIndex) {
        currentSession?.mediaPath?.let { path ->
            val mediaFile = File(context.filesDir, "routines/${routine.id}/$path")
            if (mediaFile.exists()) {
                Uri.fromFile(mediaFile)
            } else null
        }
    }
    
    // Initialize first session
    LaunchedEffect(currentSessionIndex) {
        currentSession?.let { session ->
            sessionTimeLeft = session.duration
            isResting = false
            restTimeLeft = 0
            
            // Speak session name
            speak(session.audioLabel)
        }
    }
    
    // Timer logic
    LaunchedEffect(isRunning, sessionTimeLeft, restTimeLeft, isResting) {
        if (!isRunning || workoutComplete) return@LaunchedEffect
        
        if (isResting) {
            // Rest timer
            while (restTimeLeft > 0 && isResting && isRunning) {
                delay(1000)
                restTimeLeft--
            }
            
            if (restTimeLeft <= 0 && isRunning) {
                // Rest complete, move to next session
                moveToNextSession()
            }
        } else {
            // Session timer (if timed)
            if (sessionTimeLeft != null && sessionTimeLeft!! > 0) {
                while (sessionTimeLeft!! > 0 && !isResting && isRunning) {
                    delay(1000)
                    sessionTimeLeft = sessionTimeLeft!! - 1
                }
                
                if (sessionTimeLeft!! <= 0 && !isResting && isRunning) {
                    // Session complete, start rest
                    startRest()
                }
            }
        }
    }
    
    fun startRest() {
        currentSession?.let { session ->
            if (session.restAfter > 0) {
                isResting = true
                restTimeLeft = session.restAfter
                speak("Rest for ${session.restAfter} seconds")
            } else {
                moveToNextSession()
            }
        }
    }
    
    fun moveToNextSession() {
        if (currentSessionIndex < allSessions.size - 1) {
            currentSessionIndex++
        } else {
            // Workout complete
            workoutComplete = true
            isRunning = false
            speak("Workout complete! Great job!")
        }
    }
    
    fun skipToNext() {
        if (isResting) {
            // Skip rest, go to next session
            moveToNextSession()
        } else {
            // Skip to rest or next session
            startRest()
        }
    }
    
    fun toggleTimer() {
        isRunning = !isRunning
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(routine.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (workoutComplete) {
                // Completion screen
                WorkoutCompleteScreen(
                    routineName = routine.name,
                    onDone = onBack
                )
            } else if (currentSession != null) {
                // Workout screen
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Session info with media
                    SessionDisplay(
                        session = currentSession,
                        sessionNumber = currentSessionIndex + 1,
                        totalSessions = allSessions.size,
                        timeLeft = if (isResting) restTimeLeft else sessionTimeLeft,
                        isResting = isResting,
                        isRunning = isRunning,
                        mediaUri = mediaUri
                    )
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    // Controls
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Previous button
                        OutlinedButton(
                            onClick = {
                                if (currentSessionIndex > 0) {
                                    currentSessionIndex--
                                }
                            },
                            enabled = currentSessionIndex > 0,
                            modifier = Modifier.size(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Prev", fontSize = 12.sp)
                        }
                        
                        // Play/Pause button
                        Button(
                            onClick = { toggleTimer() },
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(20.dp)),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRunning) 
                                    MaterialTheme.colorScheme.tertiary 
                                else 
                                    MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                text = if (isRunning) "Pause" else "Start",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        // Skip button
                        OutlinedButton(
                            onClick = { skipToNext() },
                            modifier = Modifier.size(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                Icons.Default.SkipNext,
                                contentDescription = "Skip",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun SessionDisplay(
    session: Session,
    sessionNumber: Int,
    totalSessions: Int,
    timeLeft: Int?,
    isResting: Boolean,
    isRunning: Boolean,
    mediaUri: Uri?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Progress indicator
        Text(
            text = "Session $sessionNumber of $totalSessions",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Session type badge
        val badgeColor = if (isResting) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        }
        
        val badgeText = if (isResting) {
            "Rest"
        } else {
            when (session.type) {
                SessionType.MOVEMENT -> "Movement"
                SessionType.REST -> "Rest"
            }
        }
        
        Surface(
            color = badgeColor,
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = badgeText,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelLarge,
                color = if (isResting) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                }
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Session name
        Text(
            text = session.name,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Media display (if available and not resting)
        if (!isResting && mediaUri != null) {
            MediaView(
                uri = mediaUri,
                mediaType = session.mediaType,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Timer
        if (timeLeft != null) {
            val minutes = timeLeft / 60
            val seconds = timeLeft % 60
            val timeText = String.format("%02d:%02d", minutes, seconds)
            
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = if (isResting) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        } else {
            Text(
                text = "No timer - tap Skip when done",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // Running indicator
        if (isRunning) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "● Running",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun MediaView(
    uri: Uri,
    mediaType: MediaType?,
    modifier: Modifier = Modifier
) {
    when (mediaType) {
        MediaType.VIDEO -> {
            VideoPlayer(uri, modifier)
        }
        MediaType.IMAGE, MediaType.GIF, null -> {
            // Coil handles both images and GIFs automatically
            AsyncImage(
                model = uri,
                contentDescription = "Session media",
                modifier = modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        else -> {
            // Fallback for unknown types - treat as image
            AsyncImage(
                model = uri,
                contentDescription = "Session media",
                modifier = modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun VideoPlayer(
    uri: Uri,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }
    
    DisposableEffect(Unit) {
        exoPlayer = ExoPlayer.Builder(context)
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(uri))
                prepare()
                playWhenReady = true
                repeatMode = Player.REPEAT_MODE_ONE
            }
        
        onDispose {
            exoPlayer?.release()
        }
    }
    
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false // Hide default controls
                keepScreenOn = true
            }
        },
        modifier = modifier
    )
}

@Composable
fun WorkoutCompleteScreen(routineName: String, onDone: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🎉",
            fontSize = 72.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Workout Complete!",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = routineName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Great job! You crushed it!",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Done", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
