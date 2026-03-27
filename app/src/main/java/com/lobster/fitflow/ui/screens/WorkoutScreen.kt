package com.lobster.fitflow.ui.screens

import android.content.Context
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.ui.window.Dialog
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
    val progress = ((currentSessionIndex + 1).toFloat() / allSessions.size) * 100
    
    // Get media URI for current session
    val mediaUri = remember(currentSession, currentSessionIndex) {
        currentSession?.mediaPath?.let { path ->
            val mediaFile = File(context.filesDir, "routines/${routine.id}/$path")
            if (mediaFile.exists()) {
                Uri.fromFile(mediaFile)
            } else null
        }
    }
    
    // Helper function references (to handle mutual recursion)
    lateinit var startRest: () -> Unit
    lateinit var moveToNextSession: () -> Unit
    
    moveToNextSession = {
        if (currentSessionIndex < allSessions.size - 1) {
            currentSessionIndex++
        } else {
            workoutComplete = true
            isRunning = false
            speak("Workout complete! Great job!")
        }
    }
    
    startRest = {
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
    
    fun skipToNext() {
        if (isResting) {
            moveToNextSession()
        } else {
            startRest()
        }
    }
    
    fun toggleTimer() {
        isRunning = !isRunning
    }
    
    // Initialize first session
    LaunchedEffect(currentSessionIndex) {
        currentSession?.let { session ->
            sessionTimeLeft = session.duration
            isResting = false
            restTimeLeft = 0
            speak(session.audioLabel)
        }
    }
    
    // Timer logic
    LaunchedEffect(isRunning, sessionTimeLeft, restTimeLeft, isResting) {
        if (!isRunning || workoutComplete) return@LaunchedEffect
        
        if (isResting) {
            while (restTimeLeft > 0 && isResting && isRunning) {
                delay(1000)
                restTimeLeft--
            }
            if (restTimeLeft <= 0 && isRunning) {
                moveToNextSession()
            }
        } else {
            if (sessionTimeLeft != null && sessionTimeLeft!! > 0) {
                while (sessionTimeLeft!! > 0 && !isResting && isRunning) {
                    delay(1000)
                    sessionTimeLeft = sessionTimeLeft!! - 1
                }
                if (sessionTimeLeft!! <= 0 && !isResting && isRunning) {
                    startRest()
                }
            }
        }
    }
    
    Scaffold(
        topBar = {
            // Fixed top progress bar (matches Stitch exactly)
            Column {
                Spacer(modifier = Modifier.height(32.dp))
                // Progress info
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Movement ${currentSessionIndex + 1} of ${allSessions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "${progress.toInt()}% Complete",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Progress bar
                LinearProgressIndicator(
                    progress = progress / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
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
            } else if (isResting) {
                // Rest screen
                RestScreen(
                    restTimeLeft = restTimeLeft,
                    onNextUp = allSessions.getOrNull(currentSessionIndex + 1),
                    currentRound = (currentSessionIndex / allSessions.size) + 1,
                    totalRounds = 1,
                    onSkip = { skipToNext() }
                )
            } else if (currentSession != null) {
                // Active movement screen
                ActiveMovementScreen(
                    session = currentSession,
                    sessionNumber = currentSessionIndex + 1,
                    totalSessions = allSessions.size,
                    timeLeft = sessionTimeLeft,
                    isRunning = isRunning,
                    mediaUri = mediaUri,
                    onStartPause = { toggleTimer() },
                    onNext = { skipToNext() }
                )
            }
        }
    }
}

@Composable
fun ActiveMovementScreen(
    session: Session,
    sessionNumber: Int,
    totalSessions: Int,
    timeLeft: Int?,
    isRunning: Boolean,
    mediaUri: Uri?,
    onStartPause: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // FitFlow logo/title
        Text(
            text = "FitFlow",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.align(Alignment.Start)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Media card (4:3 aspect ratio)
        if (mediaUri != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                AsyncImage(
                    model = mediaUri,
                    contentDescription = session.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                // Gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(
                                    androidx.compose.ui.graphics.Color.Transparent,
                                    androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
                
                // Form Preview badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Form Preview",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Session info
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Current Movement",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = session.name,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 44.sp
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Instructions
        if (session.type == SessionType.MOVEMENT) {
            Text(
                text = "Instructions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Sample instructions (would be part of session data in future)
            InstructionItem(
                number = 1,
                text = "Start in a stable position with core engaged"
            )
            InstructionItem(
                number = 2,
                text = "Focus on proper form over speed"
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Timer
        if (timeLeft != null) {
            val minutes = timeLeft / 60
            val seconds = timeLeft % 60
            val timeText = String.format("%02d:%02d", minutes, seconds)
            
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                lineHeight = 80.sp,
                letterSpacing = (-2).sp
            )
        } else {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = "No Timer - Go at your pace",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Action button
        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = "Next Movement",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Start/Pause button
        OutlinedButton(
            onClick = onStartPause,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text(
                text = if (isRunning) "Pause" else "Start",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun InstructionItem(number: Int, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun RestScreen(
    restTimeLeft: Int,
    onNextUp: Session?,
    currentRound: Int,
    totalRounds: Int,
    onSkip: () -> Unit
) {
    val minutes = restTimeLeft / 60
    val seconds = restTimeLeft % 60
    val timeText = String.format("%02d:%02d", minutes, seconds)
    
    // Rest timer gradient (from Stitch)
    val restGradient = androidx.compose.ui.graphics.Brush.radialGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
        )
    )
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(restGradient),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FitFlow",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            
            IconButton(onClick = onSkip) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Close,
                    contentDescription = "Close",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Timer - huge display like Stitch
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Take a breath",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = timeText,
                fontSize = 120.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 120.sp,
                letterSpacing = (-4).sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif
            )
        }
        
        Spacer(modifier = Modifier.weight(0.5f))
        
        // Skip button
        Button(
            onClick = onSkip,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = "Skip Rest",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Next Up preview
        if (onNextUp != null) {
            NextUpCard(session = onNextUp, round = currentRound, totalRounds = totalRounds)
        }
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun NextUpCard(session: Session, round: Int, totalRounds: Int) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Thumbnail placeholder
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                )
            }
            
            // Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Next Up",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = "Round $round/$totalRounds",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = session.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (session.duration == null) "No timer" else "${session.duration}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutCompleteScreen(routineName: String, onDone: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🎉",
                fontSize = 80.sp
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Flow Complete!",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = routineName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "You crushed it! Great work!",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(
                    text = "Done",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
