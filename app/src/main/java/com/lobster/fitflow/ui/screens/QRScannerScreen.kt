package com.lobster.fitflow.ui.screens

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.lobster.fitflow.data.model.Routine
import com.lobster.fitflow.data.model.RoutineImportResult
import com.lobster.fitflow.util.RoutineImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRScannerScreen(
    onRoutineImported: (Routine) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isScanning by remember { mutableStateOf(true) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Scan QR Code",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = Color.Black
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Camera preview
            CameraPreview(
                onBarcodeScanned = { qrData ->
                    if (isScanning) {
                        isScanning = false
                        processQRData(context, qrData, onRoutineImported) { success, error ->
                            if (success) {
                                showSuccessDialog = true
                            } else {
                                errorMessage = error ?: "Unknown error"
                                showErrorDialog = true
                                isScanning = true // Allow retry
                            }
                        }
                    }
                },
                lifecycleOwner = lifecycleOwner
            )
            
            // Overlay with scanning frame
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                // Scanning frame
                Box(
                    modifier = Modifier
                        .size(250.dp)
                        .align(Alignment.Center)
                        .background(
                            color = Color.Transparent,
                            border = androidx.compose.ui.graphics.Brush.strokeBorder(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                )
                
                // Instructions
                Text(
                    text = "Align QR code within the frame",
                    modifier = Modifier.align(Alignment.BottomCenter),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    fontSize = 16.sp
                )
                
                Spacer(modifier = Modifier.height(100.dp))
            }
            
            // Close button
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
    
    // Success dialog
    if (showSuccessDialog) {
        Dialog(onDismissRequest = { onBack() }) {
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
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "✅",
                        fontSize = 64.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Routine Imported!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "The routine has been added to your list.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = { onBack() },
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
    }
    
    // Error dialog
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { 
                showErrorDialog = false
                isScanning = true
            },
            title = { Text("Import Failed") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showErrorDialog = false
                        isScanning = true
                    }
                ) {
                    Text("Try Again")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showErrorDialog = false
                        onBack()
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun CameraPreview(
    onBarcodeScanned: (String) -> Unit,
    lifecycleOwner: LifecycleOwner
) {
    val context = LocalContext.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    
    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
            
            val executor = ContextCompat.getMainExecutor(ctx)
            
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(executor) { imageProxy ->
                            processImageProxy(imageProxy, onBarcodeScanned)
                        }
                    }
                
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    Log.e("CameraPreview", "Camera binding failed", e)
                }
            }, executor)
            
            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

private fun processImageProxy(
    imageProxy: ImageProxy,
    onBarcodeScanned: (String) -> Unit
) {
    val mediaImage = imageProxy.image ?: return
    
    val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    val scanner = BarcodeScanning.getClient()
    
    scanner.process(image)
        .addOnSuccessListener { barcodes ->
            for (barcode in barcodes) {
                barcode.rawValue?.let { value ->
                    onBarcodeScanned(value)
                }
            }
        }
        .addOnFailureListener { e ->
            Log.e("QRScanner", "Barcode scanning failed", e)
        }
        .addOnCompleteListener {
            imageProxy.close()
        }
}

private fun processQRData(
    context: Context,
    qrData: String,
    onRoutineImported: (Routine) -> Unit,
    onComplete: (Boolean, String?) -> Unit
) {
    GlobalScope.launch(Dispatchers.IO) {
        try {
            // Parse QR data as JSON
            val json = JSONObject(qrData)
            val routineJson = json.getJSONObject("routine")
            
            // Create routine object (simplified - no media from QR)
            val routine = parseRoutineFromJson(routineJson)
            
            // Save routine to internal storage
            val routinesDir = File(context.filesDir, "routines")
            if (!routinesDir.exists()) {
                routinesDir.mkdirs()
            }
            
            val routineDir = File(routinesDir, routine.id)
            routineDir.mkdirs()
            
            // Save manifest
            val manifestFile = File(routineDir, "manifest.json")
            manifestFile.writeText(qrData)
            
            withContext(Dispatchers.Main) {
                onRoutineImported(routine)
                onComplete(true, null)
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                onComplete(false, "Invalid QR code: ${e.message}")
            }
        }
    }
}

private fun parseRoutineFromJson(routineJson: JSONObject): Routine {
    val sessionsJson = routineJson.getJSONArray("sessions")
    val sessions = mutableListOf<com.lobster.fitflow.data.model.Session>()
    
    for (i in 0 until sessionsJson.length()) {
        val sessionJson = sessionsJson.getJSONObject(i)
        val type = when (sessionJson.optString("type", "movement").lowercase()) {
            "rest" -> com.lobster.fitflow.data.model.SessionType.REST
            else -> com.lobster.fitflow.data.model.SessionType.MOVEMENT
        }
        
        sessions.add(
            com.lobster.fitflow.data.model.Session(
                id = sessionJson.optString("id", "session-$i"),
                type = type,
                name = sessionJson.optString("name", "Unknown"),
                duration = if (sessionJson.has("duration") && !sessionJson.isNull("duration"))
                    sessionJson.optInt("duration") else null,
                restAfter = sessionJson.optInt("restAfter", 0),
                mediaPath = null, // QR doesn't include media
                mediaType = null,
                audioLabel = sessionJson.optString("audioLabel", sessionJson.optString("name")),
                order = i
            )
        )
    }
    
    return Routine(
        id = routineJson.optString("id", "routine-${System.currentTimeMillis()}"),
        name = routineJson.optString("name", "Imported Routine"),
        description = routineJson.optString("description", ""),
        createdAt = routineJson.optLong("createdAt", System.currentTimeMillis()),
        updatedAt = routineJson.optLong("updatedAt", System.currentTimeMillis()),
        sessions = sessions,
        coverMediaPath = null
    )
}
