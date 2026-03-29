package com.lobster.fitflow.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.lobster.fitflow.data.MockData
import com.lobster.fitflow.ui.screens.QRScannerScreen
import com.lobster.fitflow.data.model.Routine
import com.lobster.fitflow.data.model.SessionType
import com.lobster.fitflow.util.RoutineImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// Import QRScannerScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    
    // Combine mock data with imported routines
    var importedRoutines by remember { mutableStateOf<List<Routine>>(emptyList()) }
    val allRoutines = MockData.routines + importedRoutines
    
    var selectedRoutine by remember { mutableStateOf<Routine?>(null) }
    var showRoutinePreview by remember { mutableStateOf(false) }
    var showWorkout by remember { mutableStateOf(false) }
    var showQRScanner by remember { mutableStateOf(false) }
    var showImportMenu by remember { mutableStateOf(false) }
    
    // Import functionality
    val importer = remember { RoutineImporter(context) }
    
    // File picker launcher - use OpenDocument to get local file browser
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            // Copy to temp file and import
            val tempFile = File.createTempFile("routine_", ".routine", context.cacheDir)
            context.contentResolver.openInputStream(it)?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            
            // Import in background
            GlobalScope.launch(Dispatchers.IO) {
                val result = importer.importRoutine(tempFile)
                withContext(Dispatchers.Main) {
                    if (result.success && result.routine != null) {
                        val routine = result.routine
                        val alreadyExists = importedRoutines.any { existing -> existing.id == routine.id }
                        importedRoutines = importedRoutines
                            .filterNot { existing -> existing.id == routine.id } + routine
                        Toast.makeText(
                            context,
                            if (alreadyExists) "Updated: ${routine.name}" else "Imported: ${routine.name}",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(context, "Import failed: ${result.error}", Toast.LENGTH_LONG).show()
                    }
                    tempFile.delete()
                }
            }
        }
    }
    
    // Permission launcher for Android 13+ (not needed for OpenDocument, but keeping for compatibility)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launcher.launch(arrayOf("application/zip", "application/json", "*/*"))
        } else {
            Toast.makeText(context, "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "FitFlow",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    Box {
                        IconButton(onClick = { showImportMenu = true }) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Import routine",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        // Simple dropdown menu
                        if (showImportMenu) {
                            androidx.compose.material3.DropdownMenu(
                                expanded = showImportMenu,
                                onDismissRequest = { showImportMenu = false }
                            ) {
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Scan QR Code") },
                                    onClick = {
                                        showImportMenu = false
                                        showQRScanner = true
                                    },
                                    leadingIcon = {
                                        Icon(
                                            androidx.compose.material.icons.Icons.Default.QrCodeScanner,
                                            contentDescription = null
                                        )
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Import from File") },
                                    onClick = {
                                        showImportMenu = false
                                        launcher.launch(arrayOf("application/zip", "application/json", "*/*"))
                                    },
                                    leadingIcon = {
                                        Icon(
                                            androidx.compose.material.icons.Icons.Default.FolderOpen,
                                            contentDescription = null
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Welcome header - matches Stitch exactly
            item {
                Column {
                    Text(
                        text = "Hello, Sarah!",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 40.sp
                    )
                    Text(
                        text = "Ready for your flow?",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        lineHeight = 40.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Find your rhythm today with a mindful practice tailored to your energy levels.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 24.sp,
                        modifier = Modifier.widthIn(max = 400.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Routine cards
            items(allRoutines, key = { it.id }) { routine ->
                RoutineHeroCard(
                    routine = routine,
                    onClick = {
                        selectedRoutine = routine
                        showRoutinePreview = true
                    }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
    
    // Routine preview dialog
    if (showRoutinePreview && selectedRoutine != null) {
        RoutinePreviewDialog(
            routine = selectedRoutine!!,
            onDismiss = { showRoutinePreview = false },
            onStartWorkout = {
                showRoutinePreview = false
                showWorkout = true
            }
        )
    }
    
    // Workout screen
    if (showWorkout && selectedRoutine != null) {
        WorkoutScreen(
            routine = selectedRoutine!!,
            onBack = {
                showWorkout = false
                selectedRoutine = null
            }
        )
    }
    
    // QR Scanner screen
    if (showQRScanner) {
        QRScannerScreen(
            onRoutineImported = { routine ->
                importedRoutines = importedRoutines + routine
            },
            onBack = {
                showQRScanner = false
            }
        )
    }
}

@Composable
fun RoutineHeroCard(routine: Routine, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        // Background image from mock data (using placeholder colors for now)
        val imageColors = listOf(
            androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(Color(0xFF667eea), Color(0xFF764ba2))
            ),
            androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(Color(0xFFf093fb), Color(0xFFf5576c))
            ),
            androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(Color(0xFF4facfe), Color(0xFF00f2fe))
            ),
            androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(Color(0xFF43e97b), Color(0xFF38f9d7))
            ),
            androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(Color(0xFFfa709a), Color(0xFFfee140))
            )
        )
        val brush = imageColors[routine.sessions.size % imageColors.size]
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush)
        )
        
        // Gradient overlay (from Stitch)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color.Transparent,
                            androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.6f)
                        )
                    )
                )
        )
        
        // Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column {
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color.White,
                    lineHeight = 36.sp
                )
            }
            
            // Play button (from Stitch)
            FloatingActionButton(
                onClick = onClick,
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.BottomEnd),
                containerColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(28.dp),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 12.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Start workout",
                    tint = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun InfoChip(text: String) {
    Surface(
        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = androidx.compose.ui.graphics.Color.White
        )
    }
}

@Composable
fun RoutinePreviewDialog(routine: Routine, onDismiss: () -> Unit, onStartWorkout: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                
                if (routine.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = routine.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Movement Sequence",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Session list
                routine.sessions.forEachIndexed { index, session ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Number circle
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        
                        // Session info
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (session.duration == null) {
                                    "No timer"
                                } else {
                                    "${session.duration}s"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        // Icon
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Start button
                Button(
                    onClick = onStartWorkout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text(
                        text = "Start Flow",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Cancel button
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}
