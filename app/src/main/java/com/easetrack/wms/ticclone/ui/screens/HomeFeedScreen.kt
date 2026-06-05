package com.easetrack.wms.ticclone.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ModeComment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.easetrack.wms.ticclone.data.Comment
import com.easetrack.wms.ticclone.data.Video
import com.easetrack.wms.ticclone.data.TicTokViewModel
import com.easetrack.wms.ticclone.ui.components.VideoPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class HeartSpawn(val id: Long, val x: Float, val y: Float)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    viewModel: TicTokViewModel,
    initialVideoId: String? = null,
    onClearFilter: () -> Unit = {}
) {
    val videos by viewModel.videos.collectAsState()
    val scope = rememberCoroutineScope()

    // Determine initial page
    val initialPageIndex = remember(initialVideoId, videos) {
        if (initialVideoId != null) {
            val idx = videos.indexOfFirst { it.id == initialVideoId }
            if (idx != -1) idx else 0
        } else {
            0
        }
    }

    // Pager state
    val pagerState = rememberPagerState(
        initialPage = initialPageIndex,
        pageCount = { videos.size }
    )

    // Clear filter once scrolling away
    LaunchedEffect(pagerState.currentPage) {
        if (initialVideoId != null && pagerState.currentPage != initialPageIndex) {
            onClearFilter()
        }
    }

    var selectedVideoForComments by remember { mutableStateOf<Video?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (videos.isNotEmpty()) {
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { index -> videos.getOrNull(index)?.id ?: index }
            ) { page ->
                val video = videos[page]
                val isVisible = pagerState.currentPage == page

                VideoFeedItem(
                    video = video,
                    isPlaying = isVisible,
                    onLikeToggle = { viewModel.toggleLike(video.id) },
                    onFollowToggle = { viewModel.toggleFollow(video.id) },
                    onCommentsClick = { selectedVideoForComments = video }
                )
            }

            // Top Header: "Following" and "For You" tabs overlay
            FeedTabsOverlay(modifier = Modifier.align(Alignment.TopCenter))
        } else {
            // Loading placeholder
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFFE2C55))
            }
        }

        // Modal Comments Sheet
        if (selectedVideoForComments != null) {
            val activeVideo = videos.find { it.id == selectedVideoForComments!!.id } ?: selectedVideoForComments!!
            ModalBottomSheet(
                onDismissRequest = { selectedVideoForComments = null },
                sheetState = sheetState,
                containerColor = Color(0xFF1E1E1E),
                contentColor = Color.White,
                scrimColor = Color.Black.copy(alpha = 0.5f)
            ) {
                CommentsBottomSheetContent(
                    video = activeVideo,
                    onCommentSubmit = { text ->
                        viewModel.addComment(activeVideo.id, text)
                    },
                    onLikeCommentToggle = { commentId ->
                        viewModel.toggleCommentLike(activeVideo.id, commentId)
                    }
                )
            }
        }
    }
}

@Composable
fun VideoFeedItem(
    video: Video,
    isPlaying: Boolean,
    onLikeToggle: () -> Unit,
    onFollowToggle: () -> Unit,
    onCommentsClick: () -> Unit
) {
    var isPaused by remember { mutableStateOf(false) }
    val floatingHearts = remember { mutableStateListOf<HeartSpawn>() }
    val playPauseScope = rememberCoroutineScope()

    // Resume playing when swiped back
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            isPaused = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            // Gesture listener: double tap for like, single tap to pause/play
            .pointerInput(video.id) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        val newHeart = HeartSpawn(
                            id = System.currentTimeMillis(),
                            x = offset.x,
                            y = offset.y
                        )
                        floatingHearts.add(newHeart)
                        if (!video.isLiked) {
                            onLikeToggle()
                        }
                    },
                    onTap = {
                        isPaused = !isPaused
                    }
                )
            }
    ) {
        // Video player
        VideoPlayer(
            videoUrl = video.videoUrl,
            isPlaying = isPlaying && !isPaused,
            modifier = Modifier.fillMaxSize()
        )

        // Dark gradients to overlay text
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.55f)
                        )
                    )
                )
        )

        // Play overlay icon when paused
        if (isPaused) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Paused",
                tint = Color.White.copy(alpha = 0.65f),
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.Center)
                    .scale(1.2f)
            )
        }

        // Floating Hearts Overlay (Double tap animations)
        floatingHearts.forEach { heart ->
            key(heart.id) {
                FloatingHeart(
                    x = heart.x,
                    y = heart.y,
                    onAnimationEnd = { floatingHearts.remove(heart) }
                )
            }
        }

        // Left Bottom Information Panel (Username, Caption, Music)
        VideoInfoPanel(
            video = video,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.78f)
                .padding(start = 16.dp, bottom = 16.dp)
        )

        // Right Sidebar Actions (Avatar, Likes, Comments, Shares, vinyl disc)
        VideoActionsPanel(
            video = video,
            onLikeToggle = onLikeToggle,
            onFollowToggle = onFollowToggle,
            onCommentsClick = onCommentsClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 16.dp)
        )
    }
}

@Composable
fun FeedTabsOverlay(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableStateOf("For You") }
    
    Row(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Following",
            color = if (selectedTab == "Following") Color.White else Color.White.copy(alpha = 0.6f),
            fontSize = 16.sp,
            fontWeight = if (selectedTab == "Following") FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier
                .clickable { selectedTab = "Following" }
                .padding(horizontal = 12.dp)
        )
        Box(
            modifier = Modifier
                .size(1.dp, 12.dp)
                .background(Color.White.copy(alpha = 0.4f))
        )
        Text(
            text = "For You",
            color = if (selectedTab == "For You") Color.White else Color.White.copy(alpha = 0.6f),
            fontSize = 16.sp,
            fontWeight = if (selectedTab == "For You") FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier
                .clickable { selectedTab = "For You" }
                .padding(horizontal = 12.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoInfoPanel(
    video: Video,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "@${video.creatorHandle}",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = video.caption,
            color = Color.White.copy(alpha = 0.95f),
            fontSize = 14.sp,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        
        // Music Title loop marquee
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.MusicNote,
                contentDescription = "Music",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                Text(
                    text = video.musicName,
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee()
                )
            }
        }
    }
}

@Composable
fun VideoActionsPanel(
    video: Video,
    onLikeToggle: () -> Unit,
    onFollowToggle: () -> Unit,
    onCommentsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Rotational vinyl record animation
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Creator profile avatar with follow button
        Box(
            modifier = Modifier
                .padding(bottom = 6.dp)
                .size(50.dp)
        ) {
            // Profile image
            AsyncImage(
                model = video.creatorAvatarUrl,
                contentDescription = "Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color.White, CircleShape)
            )

            // Follow "+" button
            if (!video.isFollowed) {
                val followScale = remember { Animatable(1f) }
                val scope = rememberCoroutineScope()
                
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 6.dp)
                        .size(20.dp)
                        .scale(followScale.value)
                        .clip(CircleShape)
                        .background(Color(0xFFFE2C55))
                        .clickable {
                            scope.launch {
                                followScale.animateTo(1.4f, spring(dampingRatio = 0.4f))
                                onFollowToggle()
                                followScale.animateTo(1f, tween(100))
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Follow",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // Like button
        val likeScale = remember { Animatable(1f) }
        val likeScope = rememberCoroutineScope()
        
        ActionItem(
            icon = Icons.Filled.Favorite,
            tint = if (video.isLiked) Color(0xFFFE2C55) else Color.White,
            countLabel = formatCount(video.likesCount),
            iconModifier = Modifier.scale(likeScale.value),
            onClick = {
                likeScope.launch {
                    likeScale.animateTo(1.3f, spring(dampingRatio = 0.5f))
                    onLikeToggle()
                    likeScale.animateTo(1f, tween(100))
                }
            }
        )

        // Comments button
        ActionItem(
            icon = Icons.Outlined.ModeComment,
            tint = Color.White,
            countLabel = formatCount(video.commentsCount),
            onClick = onCommentsClick
        )

        // Share button
        ActionItem(
            icon = Icons.Filled.Share,
            tint = Color.White,
            countLabel = formatCount(video.sharesCount),
            onClick = {}
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Spinning vinyl record disc
        Box(
            modifier = Modifier
                .size(40.dp)
                .rotate(rotation)
                .clip(CircleShape)
                .background(Color(0xFF222222))
                .border(6.dp, Color(0xFF111111), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = video.creatorAvatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun ActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    countLabel: String,
    iconModifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = iconModifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = countLabel,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun FloatingHeart(
    x: Float,
    y: Float,
    onAnimationEnd: () -> Unit
) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    val yOffset = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1.3f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow)
            )
            scale.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(200)
            )
        }
        launch {
            rotation.animateTo(
                targetValue = (-35..35).random().toFloat(),
                animationSpec = tween(500)
            )
        }
        launch {
            delay(500)
            launch {
                alpha.animateTo(0f, tween(300))
            }
            launch {
                yOffset.animateTo(-200f, tween(300))
            }
            delay(300)
            onAnimationEnd()
        }
    }

    Icon(
        imageVector = Icons.Filled.Favorite,
        contentDescription = null,
        tint = Color(0xFFFE2C55),
        modifier = Modifier
            .offset { IntOffset(x.roundToInt() - 80, y.roundToInt() - 80 + yOffset.value.roundToInt()) }
            .size(80.dp)
            .scale(scale.value)
            .rotate(rotation.value)
            .alpha(alpha.value)
    )
}

@Composable
fun CommentsBottomSheetContent(
    video: Video,
    onCommentSubmit: (String) -> Unit,
    onLikeCommentToggle: (String) -> Unit
) {
    var commentText by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.7f)
            .navigationBarsPadding()
    ) {
        // Comment count header
        Text(
            text = "${video.commentsCount} comments",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 12.dp)
        )
        
        Divider(color = Color.White.copy(alpha = 0.1f))

        // Comment list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            items(video.comments) { comment ->
                CommentItem(
                    comment = comment,
                    onLikeToggle = { onLikeCommentToggle(comment.id) }
                )
            }
        }

        Divider(color = Color.White.copy(alpha = 0.1f))

        // Bottom text field to submit comment
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?w=100",
                contentDescription = "My Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextField(
                value = commentText,
                onValueChange = { commentText = it },
                placeholder = { Text("Add comment...", color = Color.Gray, fontSize = 14.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF2C2C2C),
                    unfocusedContainerColor = Color(0xFF2C2C2C),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (commentText.trim().isNotEmpty()) {
                        onCommentSubmit(commentText)
                        commentText = ""
                    }
                }),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (commentText.trim().isNotEmpty()) {
                        onCommentSubmit(commentText)
                        commentText = ""
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Send,
                    contentDescription = "Send",
                    tint = Color(0xFFFE2C55)
                )
            }
        }
    }
}

@Composable
fun CommentItem(
    comment: Comment,
    onLikeToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        AsyncImage(
            model = comment.avatarUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = comment.username,
                color = Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = comment.text,
                color = Color.White,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = comment.timestamp,
                color = Color.Gray,
                fontSize = 10.sp
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        
        // Comment like icon
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable { onLikeToggle() }
        ) {
            Icon(
                imageVector = if (comment.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                tint = if (comment.isLiked) Color(0xFFFE2C55) else Color.Gray,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            if (comment.likesCount > 0) {
                Text(
                    text = comment.likesCount.toString(),
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        }
    }
}

fun formatCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000f)
        count >= 1_000 -> String.format("%.1fK", count / 1_000f)
        else -> count.toString()
    }
}
