package com.easetrack.wms.ticclone.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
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

data class CampaignBanner(
    val title: String,
    val subtitle: String,
    val gradientColors: List<Color>
)

data class HashtagCategory(
    val hashtag: String,
    val views: String,
    val items: List<DiscoverVideoItem>
)

data class DiscoverVideoItem(
    val videoId: String,
    val imageUrl: String,
    val viewsCount: String
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DiscoverScreen(
    onNavigateToVideoFeed: (String) -> Unit
) {
    // Mock banner slides
    val banners = remember {
        listOf(
            CampaignBanner(
                title = "#PizzaMakingChallenge",
                subtitle = "Share your secret recipes and win cooking sets! 🍕",
                gradientColors = listOf(Color(0xFFF953C6), Color(0xFFB91D73))
            ),
            CampaignBanner(
                title = "TikTok Creator Awards 2026",
                subtitle = "Vote for your favorite creators now! 🏆",
                gradientColors = listOf(Color(0xFF1F1C2C), Color(0xFF928DAB))
            ),
            CampaignBanner(
                title = "#TravelSecrets",
                subtitle = "Show us the hidden gems in your city 🗺️",
                gradientColors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
            )
        )
    }

    // Pager for banner
    val bannerPagerState = rememberPagerState(pageCount = { banners.size })

    // Mock video groupings
    val categories = remember {
        listOf(
            HashtagCategory(
                hashtag = "naturelovers",
                views = "1.2B views",
                items = listOf(
                    DiscoverVideoItem("video_1", "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=250", "4.2M"),
                    DiscoverVideoItem("video_1", "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=250", "984K"),
                    DiscoverVideoItem("video_1", "https://images.unsplash.com/photo-1447752875215-b2761acb3c5d?w=250", "2.1M"),
                    DiscoverVideoItem("video_1", "https://images.unsplash.com/photo-1501854140801-50d01698950b?w=250", "650K")
                )
            ),
            HashtagCategory(
                hashtag = "foodies",
                views = "890M views",
                items = listOf(
                    DiscoverVideoItem("video_3", "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=250", "12.4M"),
                    DiscoverVideoItem("video_3", "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=250", "3.8M"),
                    DiscoverVideoItem("video_3", "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=250", "8.9M"),
                    DiscoverVideoItem("video_3", "https://images.unsplash.com/photo-1498837167922-ddd27525d352?w=250", "5.1M")
                )
            ),
            HashtagCategory(
                hashtag = "gaminglife",
                views = "650M views",
                items = listOf(
                    DiscoverVideoItem("video_2", "https://images.unsplash.com/photo-1612287230202-1bf1d85d1bdf?w=250", "850K"),
                    DiscoverVideoItem("video_2", "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=250", "3.2M"),
                    DiscoverVideoItem("video_2", "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=250", "1.4M"),
                    DiscoverVideoItem("video_2", "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=250", "920K")
                )
            ),
            HashtagCategory(
                hashtag = "traveldiaries",
                views = "2.4B views",
                items = listOf(
                    DiscoverVideoItem("video_4", "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?w=250", "22.5M"),
                    DiscoverVideoItem("video_4", "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=250", "8.3M"),
                    DiscoverVideoItem("video_4", "https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=250", "14.1M"),
                    DiscoverVideoItem("video_4", "https://images.unsplash.com/photo-1506929562872-bb421503ef21?w=250", "6.2M")
                )
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .statusBarsPadding()
    ) {
        // Search bar mockup
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .background(Color(0xFF262626), shape = RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Search",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Horizontal sliding banner carousel
            item {
                Column {
                    HorizontalPager(
                        state = bannerPagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) { page ->
                        val banner = banners[page]
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.horizontalGradient(banner.gradientColors))
                                .padding(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column(modifier = Modifier.fillMaxWidth(0.7f)) {
                                Text(
                                    text = banner.title,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = banner.subtitle,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    // Dot indicator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(banners.size) { index ->
                            val isActive = bannerPagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) Color.White else Color.Gray)
                            )
                        }
                    }
                }
            }

            // Categories list
            items(categories) { category ->
                HashtagSection(
                    category = category,
                    onItemClick = onNavigateToVideoFeed
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun HashtagSection(
    category: HashtagCategory,
    onItemClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Hashtag header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Hashtag circle icon
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF262626)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.hashtag,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = category.views,
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
            // "See all" chevron arrow
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { }
            ) {
                Text(
                    text = "See all",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Horizontal items row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(category.items) { item ->
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(128.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onItemClick(item.videoId) }
                ) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    // Shadow overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                )
                            )
                    )

                    // View count badge
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = item.viewsCount,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
