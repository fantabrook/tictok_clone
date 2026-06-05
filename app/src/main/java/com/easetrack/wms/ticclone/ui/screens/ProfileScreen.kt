package com.easetrack.wms.ticclone.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.easetrack.wms.ticclone.data.Video
import com.easetrack.wms.ticclone.data.TicTokViewModel

@Composable
fun ProfileScreen(
    viewModel: TicTokViewModel,
    onNavigateToVideoFeed: (String) -> Unit
) {
    val videos by viewModel.videos.collectAsState()
    var selectedTabIdx by remember { mutableStateOf(0) }

    // Filter videos uploaded by user
    val myVideos = remember(videos) {
        videos.filter { it.creatorHandle == "me_myself" }
    }

    // Filter videos liked by user
    val likedVideos = remember(videos) {
        videos.filter { it.isLiked }
    }

    // Calculate total likes count received (mocked + active user likes)
    val totalLikesCount = remember(videos) {
        val baseLikes = 283100
        val activeLikedList = videos.filter { it.creatorHandle == "me_myself" }
        val sumLikes = activeLikedList.sumOf { it.likesCount }
        baseLikes + sumLikes
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .statusBarsPadding()
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = Icons.Default.PersonAdd,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "Myself",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        // Profile Bio Details
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // User Avatar
            AsyncImage(
                model = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?w=120",
                contentDescription = "Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Handle
            Text(
                text = "@me_myself",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Analytics Row (Following, Followers, Likes)
            Row(
                modifier = Modifier.fillMaxWidth(0.85f),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                ProfileStatItem(number = "142", label = "Following")
                ProfileStatItem(number = "8.4K", label = "Followers")
                ProfileStatItem(number = formatLikes(totalLikesCount), label = "Likes")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Row(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2C2C2C),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = "Edit profile",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFF2C2C2C), RoundedCornerShape(4.dp))
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkBorder,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bio description text
            Text(
                text = "Exploring the world, one code block at a time 💻✈️\nAndroid Developer",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid Tabs (My Videos, Liked Videos, Private Lock)
        TabRow(
            selectedTabIndex = selectedTabIdx,
            containerColor = Color.Transparent,
            contentColor = Color.White,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIdx]),
                    color = Color.White
                )
            }
        ) {
            Tab(
                selected = selectedTabIdx == 0,
                onClick = { selectedTabIdx = 0 },
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.GridView,
                        contentDescription = "My Videos",
                        tint = if (selectedTabIdx == 0) Color.White else Color.Gray
                    )
                }
            )
            Tab(
                selected = selectedTabIdx == 1,
                onClick = { selectedTabIdx = 1 },
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = "Liked Videos",
                        tint = if (selectedTabIdx == 1) Color.White else Color.Gray
                    )
                }
            )
            Tab(
                selected = selectedTabIdx == 2,
                onClick = { selectedTabIdx = 2 },
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Private Videos",
                        tint = if (selectedTabIdx == 2) Color.White else Color.Gray
                    )
                }
            )
        }

        // Tab Content Grid
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTabIdx) {
                0 -> {
                    VideoThumbnailsGrid(
                        videoList = myVideos,
                        onItemClick = onNavigateToVideoFeed,
                        placeholder = "You haven't posted any videos yet."
                    )
                }
                1 -> {
                    VideoThumbnailsGrid(
                        videoList = likedVideos,
                        onItemClick = onNavigateToVideoFeed,
                        placeholder = "You haven't liked any videos yet."
                    )
                }
                2 -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Your private videos are here",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Only you can view this content",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileStatItem(
    number: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = number,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = Color.Gray,
            fontSize = 11.sp
        )
    }
}

@Composable
fun VideoThumbnailsGrid(
    videoList: List<Video>,
    onItemClick: (String) -> Unit,
    placeholder: String
) {
    if (videoList.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = placeholder,
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(1.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            items(videoList) { video ->
                ThumbnailGridItem(
                    video = video,
                    onClick = { onItemClick(video.id) }
                )
            }
        }
    }
}

@Composable
fun ThumbnailGridItem(
    video: Video,
    onClick: () -> Unit
) {
    // Get thumbnail mapping or generate abstract gradients
    val thumbnailSrc = remember(video.id) {
        when (video.id) {
            "video_1" -> "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=300"
            "video_2" -> "https://images.unsplash.com/photo-1612287230202-1bf1d85d1bdf?w=300"
            "video_3" -> "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=300"
            "video_4" -> "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?w=300"
            "video_5" -> "https://images.unsplash.com/photo-1546182990-dffeafbe841d?w=300"
            else -> {
                // Return beautiful digital gradient for user created videos
                "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=300"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f)
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = thumbnailSrc,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f))
                    )
                )
        )

        // Views count overlay bottom-left
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = if (video.creatorHandle == "me_myself" && video.id != "video_1" && video.id != "video_2" && video.id != "video_3" && video.id != "video_4" && video.id != "video_5") {
                    "0" // Brand new uploads start with 0 views
                } else {
                    formatViews(video.likesCount * 3) // Simulated views based on likes
                },
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatLikes(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000f)
        count >= 1_000 -> String.format("%.1fK", count / 1_000f)
        else -> count.toString()
    }
}

fun formatViews(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000f)
        count >= 1_000 -> String.format("%.1fK", count / 1_000f)
        else -> count.toString()
    }
}
