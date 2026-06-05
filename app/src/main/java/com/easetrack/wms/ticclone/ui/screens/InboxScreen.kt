package com.easetrack.wms.ticclone.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

data class NotificationItem(
    val id: String,
    val username: String,
    val avatarUrl: String,
    val actionText: String,
    val time: String,
    val hasActionBtn: Boolean = false,
    val actionBtnLabel: String = ""
)

@Composable
fun InboxScreen() {
    var selectedFilter by remember { mutableStateOf("All activity") }
    
    val notifications = remember {
        listOf(
            NotificationItem("1", "alex_nature", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100", "started following you", "2h ago", true, "Follow back"),
            NotificationItem("2", "gamer_boy", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100", "liked your comment: \"Price? Looks extremely...\"", "4h ago"),
            NotificationItem("3", "chef_mario", "https://images.unsplash.com/photo-1583394838336-acd977736f90?w=100", "commented: \"Tried this tonight and it...\"", "1d ago"),
            NotificationItem("4", "travel_bug", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100", "sent you a direct message: \"Hey, are you...\"", "2d ago", true, "Reply"),
            NotificationItem("5", "bella_ciao", "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=100", "started following you", "3d ago", true, "Follow back"),
            NotificationItem("6", "johndoe", "https://images.unsplash.com/photo-1599566150163-29194dcaad36?w=100", "liked your video", "1w ago")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .statusBarsPadding()
    ) {
        // Inbox Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.size(24.dp)) // spacer

            // Dropdown menu trigger
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { }
            ) {
                Text(
                    text = selectedFilter,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            // Direct message icon
            Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Messages",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Divider(color = Color.White.copy(alpha = 0.1f))

        // Activity list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(notifications) { item ->
                NotificationRow(item = item)
            }
        }
    }
}

@Composable
fun NotificationRow(item: NotificationItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // User profile avatar
        AsyncImage(
            model = item.avatarUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
        )
        
        Spacer(modifier = Modifier.width(12.dp))

        // Notification Text Details
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.username,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = item.time,
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.actionText,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                maxLines = 2
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Interactive action button
        if (item.hasActionBtn) {
            val isFollowBack = item.actionBtnLabel == "Follow back"
            Button(
                onClick = { },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFollowBack) Color(0xFFFE2C55) else Color(0xFF2E2E2E),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text(
                    text = item.actionBtnLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
