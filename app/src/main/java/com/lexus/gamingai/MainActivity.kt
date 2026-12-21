package com.lexus.gamingai

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.Manifest
import com.lexus.gamingai.voice.SpeechCommandController
import com.lexus.gamingai.voice.VoiceCommandRouter
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lexus.gamingai.devices.DeviceIdentity
import com.lexus.gamingai.vision.ScreenCaptureService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val projectionManager =
            getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        setContent {
            MaterialTheme {
                var captureMessage by remember { mutableStateOf("Screen capture has not started.") }
                var voiceStatus by remember { mutableStateOf("Tap Speak to give LEXUS a voice command.") }
                val voiceRouter = remember { VoiceCommandRouter(this) }
                val speechController = remember {
                    SpeechCommandController(this, { voiceStatus = it }, { phrase ->
                        voiceStatus = voiceRouter.execute(phrase)
                    })
                }
                val microphonePermission = rememberLauncherForActivityResult(RequestPermission()) { granted ->
                    if (granted) speechController.startListening()
                    else voiceStatus = "Microphone permission denied."
                }

                val captureLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                        val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                            putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                            putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, result.data)
                        }
                        ContextCompat.startForegroundService(this, serviceIntent)
                        captureMessage = "Capture permission granted. Capture service started."
                    } else {
                        captureMessage = "Screen capture permission was declined."
                    }
                }

                DashboardScreen(
                    deviceId = DeviceIdentity.getOrCreate(this),
                    captureMessage = captureMessage,
                    voiceStatus = voiceStatus,
                    onSpeak = { microphonePermission.launch(Manifest.permission.RECORD_AUDIO) },
                    onStartCapture = {
                        captureLauncher.launch(projectionManager.createScreenCaptureIntent())
                    },
                    onStopCapture = {
                        stopService(Intent(this, ScreenCaptureService::class.java))
                        captureMessage = "Capture service stopped."
                    }
                )
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    deviceId: String,
    captureMessage: String,
    voiceStatus: String,
    onSpeak: () -> Unit,
    onStartCapture: () -> Unit,
    onStopCapture: () -> Unit
) {
    var mode by remember { mutableStateOf("Assisted") }

    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("LEXUS Gaming AI", style = MaterialTheme.typography.headlineMedium)
                Text("Multi-device intelligent gaming agent",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                Card {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("Voice assistant", style = MaterialTheme.typography.titleMedium)
                        Text(voiceStatus, style = MaterialTheme.typography.bodySmall)
                        Button(onClick = onSpeak) { Text("Speak to LEXUS") }
                        Text("Try: open settings, open camera, open browser, or open Wi-Fi settings.",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("This device", style = MaterialTheme.typography.titleMedium)
                        Text(deviceId, style = MaterialTheme.typography.bodySmall)
                        Text("Cloud status: Not connected")
                    }
                }
            }
            item {
                Text("Gameplay mode", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    listOf("Assisted", "Automatic").forEach { option ->
                        FilterChip(
                            selected = mode == option,
                            onClick = { mode = option },
                            label = { Text(option) },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
                Text(
                    if (mode == "Automatic")
                        "Automatic control is a future milestone. The current build only prepares screen capture."
                    else
                        "Assisted mode selected. AI recommendations and permitted controls will be added next.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            item {
                Card {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("Screen vision", style = MaterialTheme.typography.titleMedium)
                        Text(captureMessage, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onStartCapture) { Text("Start capture") }
                            OutlinedButton(onClick = onStopCapture) { Text("Stop") }
                        }
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("Device network", style = MaterialTheme.typography.titleMedium)
                        Text("Hybrid design: local agents will run independently and synchronise learning when a coordinator is configured.")
                        Text("Registered devices: 1 (this device)")
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("AI training centre", style = MaterialTheme.typography.titleMedium)
                        Text("Local memory and shared-learning interfaces are scaffolded. No trained game-playing model is included yet.")
                    }
                }
            }
        }
    }
}
