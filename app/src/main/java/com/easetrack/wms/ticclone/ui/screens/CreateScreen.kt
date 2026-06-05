package com.easetrack.wms.ticclone.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easetrack.wms.ticclone.data.TicTokViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class CreateStage {
    RECORDING, METADATA, UPLOADING
}

@Composable
fun CreateScreen(
    viewModel: TicTokViewModel,
    onBack: () -> Unit,
    onPostSuccess: () -> Unit
) {
    var stage by remember { mutableStateOf(CreateStage.RECORDING) }
    var captionText by remember { mutableStateOf("#newvideo #tiktokclone #cool") }
    var recordingProgress by remember { mutableStateOf(0f) }
    var isRecording by remember { mutableStateOf(false) }
    var recordedTimeSec by remember { mutableStateOf(0) }
    
    val scope = rememberCoroutineScope()

    // Handle recording timer simulation
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingProgress = 0f
            recordedTimeSec = 0
            while (recordedTimeSec < 15 && isRecording) {
                delay(1000)
                recordedTimeSec += 1
                recordingProgress = recordedTimeSec / 15f
            }
            if (isRecording) {
                // Done recording
                isRecording = false
                stage = CreateStage.METADATA
            }
        }
    }

    when (stage) {
        CreateStage.RECORDING -> {
            CameraViewfinderScreen(
                isRecording = isRecording,
                progress = recordingProgress,
                timeSec = recordedTimeSec,
                onBack = onBack,
                onToggleRecord = {
                    if (isRecording) {
                        isRecording = false
                        stage = CreateStage.METADATA
                    } else {
                        isRecording = true
                    }
                }
            )
        }
        CreateStage.METADATA -> {
            MetadataUploadScreen(
                caption = captionText,
                onCaptionChange = { captionText = it },
                onBack = { stage = CreateStage.RECORDING },
                onPostClick = {
                    stage = CreateStage.UPLOADING
                }
            )
        }
        CreateStage.UPLOADING -> {
            UploadingOverlayScreen(
                onFinished = {
                    // Inject a cool new video link
                    viewModel.addNewVideo(
                        videoUrl = "https://www.w3schools.com/html/movie.mp4",
                        caption = captionText
                    )
                    onPostSuccess()
                }
            )
        }
    }
}

@Composable
fun CameraViewfinderScreen(
    isRecording: Boolean,
    progress: Float,
    timeSec: Int,
    onBack: () -> Unit,
    onToggleRecord: () -> Unit
) {
    var flashOn by remember { mutableStateOf(false) }
    var selectedSpeed by remember { mutableStateOf("1x") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Mock Camera Viewfinder center visualizer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
                .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1D263B), Color(0xFF0F1016))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Camera grid lines mockup
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Divider(color = Color.White.copy(alpha = 0.08f))
                Divider(color = Color.White.copy(alpha = 0.08f))
            }
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(Color.White.copy(alpha = 0.08f)))
                Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(Color.White.copy(alpha = 0.08f)))
            }

            // Viewfinder indicator icon
            Icon(
                imageVector = Icons.Default.Videocam,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.15f),
                modifier = Modifier.size(100.dp)
            )

            // Top Recording Progress Bar
            if (isRecording || progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(6.dp)
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(Color(0xFFFE2C55), RoundedCornerShape(3.dp))
                    )
                }
            }

            // Time Counter
            if (isRecording) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 24.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = String.format("00:%02d", timeSec),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Close/Back button
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
                .align(Alignment.TopStart)
                .background(Color.Black.copy(alpha = 0.4f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White
            )
        }

        // Right side camera controls
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 16.dp, end = 16.dp)
            .align(Alignment.TopEnd),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CameraControlIcon(
                icon = Icons.Default.FlipCameraAndroid,
                label = "Flip",
                onClick = {}
            )
            CameraControlIcon(
                icon = if (flashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                label = "Flash",
                onClick = { flashOn = !flashOn }
            )
            CameraControlIcon(
                icon = Icons.Default.FilterBAndW,
                label = "Filters",
                onClick = {}
            )
            CameraControlIcon(
                icon = Icons.Default.Timer,
                label = "Timer",
                onClick = {}
            )
        }

        // Bottom Capture Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Speed Selectors Row
            if (!isRecording) {
                Row(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    listOf("0.5x", "1x", "2x", "3x").forEach { speed ->
                        val isSelected = selectedSpeed == speed
                        Text(
                            text = speed,
                            color = if (isSelected) Color.Black else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Color.White else Color.Transparent)
                                .clickable { selectedSpeed = speed }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Capture/Record Button with Pulse Animation
            val infiniteTransition = rememberInfiniteTransition()
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = if (isRecording) 1.15f else 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .scale(pulseScale)
                    .border(5.dp, Color.White, CircleShape)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(if (isRecording) Color.White else Color(0xFFFE2C55))
                    .clickable { onToggleRecord() },
                contentAlignment = Alignment.Center
            ) {
                if (isRecording) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color(0xFFFE2C55), RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun CameraControlIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color.Black.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp
        )
    }
}

@Composable
fun MetadataUploadScreen(
    caption: String,
    onCaptionChange: (String) -> Unit,
    onBack: () -> Unit,
    onPostClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .statusBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Post Video",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Box(modifier = Modifier.size(48.dp)) // Spacer
        }

        Divider(color = Color.White.copy(alpha = 0.1f))

        // Caption Input and Thumbnail Preview
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Caption Box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp)
                    .background(Color(0xFF1E1E1E), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                BasicTextField(
                    value = caption,
                    onValueChange = onCaptionChange,
                    textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                    cursorBrush = SolidColor(Color(0xFFFE2C55)),
                    modifier = Modifier.fillMaxSize()
                )
                if (caption.isEmpty()) {
                    Text(
                        text = "Write a description...",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))

            // Mock Video Thumbnail
            Box(
                modifier = Modifier
                    .size(80.dp, 100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFE0E0E0), Color(0xFF8E2DE2), Color(0xFF4A00E0))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // HashTag Quick Badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("#fyp", "#viral", "#dance").forEach { tag ->
                Text(
                    text = tag,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .background(Color(0xFF2C2C2C), RoundedCornerShape(12.dp))
                        .clickable { onCaptionChange("$caption $tag") }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Divider(color = Color.White.copy(alpha = 0.05f))

        // Options List
        UploadOptionItem(
            icon = Icons.Default.Lock,
            title = "Who can watch this video",
            value = "Everyone"
        )
        UploadOptionItem(
            icon = Icons.Default.Comment,
            title = "Allow Comments",
            value = "On"
        )
        UploadOptionItem(
            icon = Icons.Default.Share,
            title = "Allow Duets / Stitch",
            value = "On"
        )

        Spacer(modifier = Modifier.weight(1f))

        // Post Button
        Button(
            onClick = onPostClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFE2C55),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(48.dp)
        ) {
            Text(
                text = "Post",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun UploadOptionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = Color.Gray,
            fontSize = 14.sp
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(16.dp)
        )
    }
    Divider(color = Color.White.copy(alpha = 0.05f))
}

@Composable
fun UploadingOverlayScreen(
    onFinished: () -> Unit
) {
    var progressPercent by remember { mutableStateOf(0) }
    
    LaunchedEffect(Unit) {
        while (progressPercent < 100) {
            delay(120) // Increment every 120ms
            progressPercent += (2..12).random()
            if (progressPercent > 100) {
                progressPercent = 100
            }
        }
        delay(300)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                progress = { progressPercent / 100f },
                modifier = Modifier.size(80.dp),
                color = Color(0xFFFE2C55),
                strokeWidth = 6.dp,
                trackColor = Color.White.copy(alpha = 0.2f),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Posting video... $progressPercent%",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Do not close the app",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}
