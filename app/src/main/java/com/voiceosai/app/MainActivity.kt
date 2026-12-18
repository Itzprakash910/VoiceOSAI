package com.voiceosai.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VoiceOSApp() }
    }
}

@Composable
private fun VoiceOSApp() {
    val context = LocalContext.current
    var transcript by remember { mutableStateOf("बोलने के लिए mic दबाएँ") }
    var status by remember { mutableStateOf("Ready") }
    var pendingAction by remember { mutableStateOf<String?>(null) }
    var history by remember { mutableStateOf(listOf("VOICE OS AI शुरू हुआ")) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) { result ->
            if (result == TextToSpeech.SUCCESS) {
                engineLanguageHint(tts = tts, fallback = Locale("hi", "IN"))
            }
        }
        tts = engine
        onDispose { engine.stop(); engine.shutdown() }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            status = "Microphone permission granted"
            startRecognition(context) { spoken ->
                transcript = spoken
                val action = CommandParser.parse(spoken)
                if (action == null) {
                    status = "Command अभी उपलब्ध नहीं है"
                } else if (action.requiresConfirmation) {
                    pendingAction = action.id
                    status = "Confirmation required"
                } else {
                    val result = ActionExecutor.execute(context, action)
                    status = result
                    history = listOf("$spoken — $result") + history
                    tts?.speak(result, TextToSpeech.QUEUE_FLUSH, null, "voiceos-result")
                }
            }
        } else status = "Microphone permission denied"
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF7C9DFF),
        secondary = Color(0xFF5CE1D6),
        background = Color(0xFF0B1020),
        surface = Color(0xFF151D32)
    )) {
        Scaffold(containerColor = Color(0xFF0B1020)) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("VOICE OS AI", style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Your voice. Your control.", color = Color(0xFF9EACCA))
                        }
                        AssistChip(onClick = {}, label = { Text(status) })
                    }
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF17264A))
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("VOICE ASSISTANT", color = Color(0xFF9DBAFF))
                            Spacer(Modifier.height(20.dp))
                            IconButton(
                                onClick = {
                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                                        == PackageManager.PERMISSION_GRANTED) {
                                        startRecognition(context) { spoken ->
                                            transcript = spoken
                                            val action = CommandParser.parse(spoken)
                                            if (action == null) status = "Command not supported yet"
                                            else if (action.requiresConfirmation) {
                                                pendingAction = action.id
                                                status = "Please confirm the action"
                                            } else {
                                                status = ActionExecutor.execute(context, action)
                                                history = listOf("$spoken — $status") + history
                                            }
                                        }
                                    } else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                modifier = Modifier.size(104.dp).background(
                                    Brush.linearGradient(listOf(Color(0xFF527BFF), Color(0xFF16B8C5))),
                                    CircleShape
                                )
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = "Start voice input",
                                    tint = Color.White, modifier = Modifier.size(44.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(transcript, color = Color.White)
                            Text("Tap microphone to speak • Hindi / English",
                                color = Color(0xFFB7C6E8), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Text("Quick commands", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SuggestionChip(onClick = {
                            val result = ActionExecutor.execute(context, VoiceAction.OpenSettings)
                            status = result
                            history = listOf("Settings — $result") + history
                        }, label = { Text("Settings खोलो") })
                        SuggestionChip(onClick = {
                            val result = ActionExecutor.execute(context, VoiceAction.OpenYouTube)
                            status = result
                            history = listOf("YouTube खोलो — $result") + history
                        }, label = { Text("YouTube खोलो") })
                    }
                }
                item {
                    Text("Command history", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                items(history.take(10)) { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF151D32))) {
                        Text(item, Modifier.fillMaxWidth().padding(14.dp), color = Color.White)
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { context.startActivity(Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Accessibility settings खोलें")
                    }
                    Text(
                        "Accessibility feature अभी opt-in foundation है। इसे चालू करने से पहले app disclosure और Play policy review पूरा करें।",
                        color = Color(0xFFFFD18A), style = MaterialTheme.typography.bodySmall
                    )
                }
                if (pendingAction != null) {
                    item {
                        AlertDialog(
                            onDismissRequest = { pendingAction = null },
                            title = { Text("पुष्टि आवश्यक है") },
                            text = { Text("यह action अभी इस starter build में execute नहीं होगा। पहले सुरक्षित action flow जोड़ा जाएगा।") },
                            confirmButton = {
                                TextButton(onClick = { pendingAction = null }) { Text("ठीक है") }
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun engineLanguageHint(tts: TextToSpeech?, fallback: Locale) {
    tts?.language = fallback
}

private fun startRecognition(context: android.content.Context, onResult: (String) -> Unit) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) return
    val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        putExtra(RecognizerIntent.EXTRA_PROMPT, "अपना आदेश बोलें")
    }
    recognizer.setRecognitionListener(object : android.speech.RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onError(error: Int) { recognizer.destroy() }
        override fun onResults(results: Bundle?) {
            val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            if (!text.isNullOrBlank()) onResult(text)
            recognizer.destroy()
        }
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    })
    recognizer.startListening(intent)
}

sealed class VoiceAction(val id: String, val requiresConfirmation: Boolean = false) {
    data object OpenSettings : VoiceAction("open_settings")
    data object OpenYouTube : VoiceAction("open_youtube")
}

object CommandParser {
    fun parse(text: String): VoiceAction? {
        val s = text.lowercase(Locale.ROOT)
        return when {
            "settings" in s || "सेटिंग" in s -> VoiceAction.OpenSettings
            "youtube" in s || "यूट्यूब" in s -> VoiceAction.OpenYouTube
            else -> null
        }
    }
}

object ActionExecutor {
    fun execute(context: android.content.Context, action: VoiceAction): String {
        return try {
            when (action) {
                VoiceAction.OpenSettings -> {
                    context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    "Settings खोली जा रही हैं"
                }
                VoiceAction.OpenYouTube -> {
                    val launch = context.packageManager.getLaunchIntentForPackage("com.google.android.youtube")
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(launch)
                        "YouTube खोला जा रहा है"
                    } else "YouTube installed नहीं है"
                }
            }
        } catch (e: Exception) {
            "Action पूरा नहीं हुआ: ${e.localizedMessage ?: "unknown error"}"
        }
    }
}
