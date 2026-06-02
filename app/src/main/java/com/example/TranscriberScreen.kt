package com.example

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

val BgColor = Color(0xFFFDF8FD)
val TextPrimary = Color(0xFF1C1B1F)
val TextSecondary = Color(0xFF49454F)
val TextAccent = Color(0xFF6750A4)
val DividerColor = Color(0xFFE7E0EC)
val CardBorder = Color(0xFFCAC4D0)
val TextMuted = Color(0xFF79747E)
val FooterBg = Color(0xFFF3EDF7)
val FabBg = Color(0xFFEADDFF)
val FabIcon = Color(0xFF21005D)
val FabShadow = Color(0xFFD0BCFF)

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TranscriberScreen(
    viewModel: TranscriptionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val audioPermissionState = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.transcribeAudioUri(context, it) }
    }

    Scaffold(
        containerColor = BgColor,
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Anubad AI", 
                        fontWeight = FontWeight.Medium,
                        fontSize = 20.sp,
                        color = TextPrimary,
                        letterSpacing = (-0.5).sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = TextSecondary)
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Outlined.History, contentDescription = "History", tint = TextSecondary)
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Outlined.AccountCircle, contentDescription = "Account", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BgColor
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(BgColor)
        ) {

            // Main Content Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Translation Output Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "ENGLISH OUTPUT",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = TextAccent
                                )
                                Text(
                                    "Translated from Bangla audio",
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Divider(color = DividerColor, thickness = 1.dp)

                        // Content
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            AnimatedContent(targetState = uiState, label = "Content") { state ->
                                when (state) {
                                    is TranscriptionState.Idle -> {
                                        Text(
                                            "Tap the microphone below to start speaking in Bangla...",
                                            color = TextMuted,
                                            fontSize = 18.sp,
                                            lineHeight = 28.sp,
                                            fontWeight = FontWeight.Light
                                        )
                                    }
                                    is TranscriptionState.Recording -> {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "Listening",
                                                color = TextPrimary,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Light
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            PulseAnimation()
                                        }
                                    }
                                    is TranscriptionState.UploadingAndTranscribing -> {
                                        Column {
                                            Text(
                                                "Translating and cleaning...",
                                                color = TextPrimary,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Light
                                            )
                                            Spacer(modifier = Modifier.height(16.dp))
                                            LinearProgressIndicator(
                                                modifier = Modifier.fillMaxWidth(0.5f),
                                                color = TextAccent,
                                                trackColor = CardBorder
                                            )
                                        }
                                    }
                                    is TranscriptionState.Success -> {
                                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                            Text(
                                                text = state.text,
                                                color = TextPrimary,
                                                fontSize = 18.sp,
                                                lineHeight = 28.sp,
                                                fontWeight = FontWeight.Light
                                            )
                                        }
                                    }
                                    is TranscriptionState.Error -> {
                                        Column {
                                            Text(
                                                text = "Error occurred",
                                                color = MaterialTheme.colorScheme.error,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = state.message,
                                                color = TextPrimary,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Light
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Footer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(FooterBg)
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = TextAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Gemini Flash • Optimized Transcription",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // Divider Hint
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Divider(modifier = Modifier.weight(1f), color = DividerColor)
                    Text(
                        "READY TO LISTEN",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                        color = TextMuted
                    )
                    Divider(modifier = Modifier.weight(1f), color = DividerColor)
                }
            }

            // Bottom Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Upload Button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable(enabled = uiState !is TranscriptionState.Recording && uiState !is TranscriptionState.UploadingAndTranscribing) {
                                audioPickerLauncher.launch("audio/*")
                            }
                            .padding(8.dp)
                            .testTag("upload_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .border(1.dp, CardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.UploadFile, contentDescription = "Upload", tint = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Upload", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                    }

                    // Main Record Button
                    Box(
                        modifier = Modifier.size(96.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Shadow
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .blur(8.dp)
                                .background(FabShadow.copy(alpha = 0.5f), CircleShape)
                        )
                        // Button
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(if (uiState is TranscriptionState.Recording) Color(0xFFFFDAD6) else FabBg, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(enabled = uiState !is TranscriptionState.UploadingAndTranscribing) {
                                    if (uiState is TranscriptionState.Recording) {
                                        viewModel.stopRecordingAndTranscribe()
                                    } else {
                                        if (audioPermissionState.status.isGranted) {
                                            viewModel.startRecording(context)
                                        } else {
                                            audioPermissionState.launchPermissionRequest()
                                        }
                                    }
                                }
                                .testTag("record_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState is TranscriptionState.Recording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = "Record",
                                tint = if (uiState is TranscriptionState.Recording) Color(0xFF410002) else FabIcon,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    // Language Button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .border(1.dp, CardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Translate, contentDescription = "Translate", tint = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Bengali", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    "Tap the microphone to start transcribing.\nThe AI will automatically filter fillers and stutters.",
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    color = TextSecondary.copy(alpha = 0.8f),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun PulseAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Box(
        modifier = Modifier
            .width(8.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(TextAccent.copy(alpha = alpha))
    )
}

