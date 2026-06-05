package com.easetrack.wms.ticclone.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.easetrack.wms.ticclone.data.TicTokViewModel

enum class TicTokTab {
    HOME, DISCOVER, CREATE, INBOX, PROFILE
}

@Composable
fun MainScreen(
    viewModel: TicTokViewModel = viewModel()
) {
    var currentTab by remember { mutableStateOf(TicTokTab.HOME) }
    var selectedVideoIdForProfileFeed by remember { mutableStateOf<String?>(null) }
    
    // Remember previous tab to return to from creation screen
    var previousTab by remember { mutableStateOf(TicTokTab.HOME) }

    // Navigation utility when user taps a thumbnail on the Profile screen
    val onNavigateToVideoFeed: (String) -> Unit = { videoId ->
        selectedVideoIdForProfileFeed = videoId
        currentTab = TicTokTab.HOME
    }

    // Scaffold with edge-to-edge handling
    Scaffold(
        bottomBar = {
            if (currentTab != TicTokTab.CREATE) {
                BottomNavigationBar(
                    selectedTab = currentTab,
                    onTabSelected = { tab ->
                        if (tab == TicTokTab.CREATE) {
                            previousTab = currentTab
                            currentTab = tab
                        } else {
                            if (tab == TicTokTab.HOME) {
                                // Reset feed filter if clicking Home tab
                                selectedVideoIdForProfileFeed = null
                            }
                            currentTab = tab
                        }
                    }
                )
            }
        },
        containerColor = Color.Black
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (currentTab != TicTokTab.CREATE) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            when (currentTab) {
                TicTokTab.HOME -> {
                    HomeFeedScreen(
                        viewModel = viewModel,
                        initialVideoId = selectedVideoIdForProfileFeed,
                        onClearFilter = { selectedVideoIdForProfileFeed = null }
                    )
                }
                TicTokTab.DISCOVER -> {
                    DiscoverScreen(
                        onNavigateToVideoFeed = onNavigateToVideoFeed
                    )
                }
                TicTokTab.CREATE -> {
                    CreateScreen(
                        viewModel = viewModel,
                        onBack = {
                            currentTab = previousTab
                        },
                        onPostSuccess = {
                            currentTab = TicTokTab.HOME
                        }
                    )
                }
                TicTokTab.INBOX -> {
                    InboxScreen()
                }
                TicTokTab.PROFILE -> {
                    ProfileScreen(
                        viewModel = viewModel,
                        onNavigateToVideoFeed = onNavigateToVideoFeed
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    selectedTab: TicTokTab,
    onTabSelected: (TicTokTab) -> Unit
) {
    // When on Home, bottom navigation is semi-transparent; elsewhere it is solid black
    val isHome = selectedTab == TicTokTab.HOME
    val backgroundColor = if (isHome) Color.Black.copy(alpha = 0.85f) else Color(0xFF121212)
    val dividerColor = if (isHome) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.15f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
    ) {
        // Subtle divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(dividerColor)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = "Home",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                isSelected = selectedTab == TicTokTab.HOME,
                isHome = isHome,
                onClick = { onTabSelected(TicTokTab.HOME) }
            )

            BottomNavItem(
                label = "Discover",
                selectedIcon = Icons.Filled.Search,
                unselectedIcon = Icons.Outlined.Search,
                isSelected = selectedTab == TicTokTab.DISCOVER,
                isHome = isHome,
                onClick = { onTabSelected(TicTokTab.DISCOVER) }
            )

            // Center + button
            CreateButton(
                onClick = { onTabSelected(TicTokTab.CREATE) }
            )

            BottomNavItem(
                label = "Inbox",
                selectedIcon = Icons.Filled.Inbox,
                unselectedIcon = Icons.Outlined.Inbox,
                isSelected = selectedTab == TicTokTab.INBOX,
                isHome = isHome,
                onClick = { onTabSelected(TicTokTab.INBOX) }
            )

            BottomNavItem(
                label = "Profile",
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                isSelected = selectedTab == TicTokTab.PROFILE,
                isHome = isHome,
                onClick = { onTabSelected(TicTokTab.PROFILE) }
            )
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    isSelected: Boolean,
    isHome: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val tintColor = if (isSelected) {
        Color.White
    } else {
        if (isHome) Color.White.copy(alpha = 0.6f) else Color.Gray
    }

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                interactionSource = interactionSource,
                indication = null, // Disable ripple to match TikTok's instant style
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tintColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = tintColor,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun CreateButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(46.dp)
            .height(28.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Red shadow border on the right, cyan shadow border on the left
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(18.dp)
                    .background(
                        Color(0xFF00F2FE),
                        shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(18.dp)
                    .background(
                        Color(0xFFFE2C55),
                        shape = RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp)
                    )
            )
        }
        // White foreground container
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(38.dp)
                .background(Color.White, shape = RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Create",
                tint = Color.Black,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
