package com.easetrack.wms.ticclone.data

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class Comment(
    val id: String = UUID.randomUUID().toString(),
    val username: String,
    val avatarUrl: String,
    val text: String,
    val timestamp: String,
    val likesCount: Int = 0,
    val isLiked: Boolean = false
)

data class Video(
    val id: String = UUID.randomUUID().toString(),
    val videoUrl: String,
    val creatorName: String,
    val creatorHandle: String,
    val creatorAvatarUrl: String,
    val caption: String,
    val musicName: String,
    val likesCount: Int,
    val commentsCount: Int,
    val sharesCount: Int,
    val isLiked: Boolean = false,
    val isFollowed: Boolean = false,
    val comments: List<Comment> = emptyList()
)

class TicTokViewModel : ViewModel() {

    private val _videos = MutableStateFlow<List<Video>>(emptyList())
    val videos: StateFlow<List<Video>> = _videos.asStateFlow()

    init {
        loadMockVideos()
    }

    private fun loadMockVideos() {
        val initialVideos = listOf(
            Video(
                id = "video_1",
                videoUrl = "https://raw.githubusercontent.com/intel-iot-devkit/sample-videos/master/car-detection.mp4",
                creatorName = "Alex Nature",
                creatorHandle = "alex_nature",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&auto=format&fit=crop&q=60",
                caption = "Morning hike in the beautiful mountains! 🌄 Breathing in that fresh air. #nature #adventure #hiking #mountains #beautiful",
                musicName = "Original Sound - Alex Nature",
                likesCount = 142300,
                commentsCount = 842,
                sharesCount = 5231,
                comments = listOf(
                    Comment(username = "johndoe", avatarUrl = "https://images.unsplash.com/photo-1599566150163-29194dcaad36?w=100", text = "This is absolutely breathtaking! Which mountain is this?", timestamp = "2h ago", likesCount = 24),
                    Comment(username = "clara_t", avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100", text = "Added to my travel list immediately!", timestamp = "5h ago", likesCount = 12),
                    Comment(username = "mountain_climber", avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100", text = "Looks like the Rockies! Incredible view.", timestamp = "1d ago", likesCount = 45)
                )
            ),
            Video(
                id = "video_2",
                videoUrl = "https://raw.githubusercontent.com/intel-iot-devkit/sample-videos/master/bottle-detection.mp4",
                creatorName = "Tech Insights",
                creatorHandle = "tech_insights",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=100&auto=format&fit=crop&q=60",
                caption = "Unboxing the future of gaming gear! 🎮 The haptic feedback on this is insane. Wait till the end! #gaming #tech #unboxing #newtech",
                musicName = "SynthWave - Cyber Beats",
                likesCount = 89200,
                commentsCount = 643,
                sharesCount = 1209,
                comments = listOf(
                    Comment(username = "gamer_boy", avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100", text = "Price? Looks extremely premium.", timestamp = "3h ago", likesCount = 8),
                    Comment(username = "techy_girl", avatarUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100", text = "Need this setup so badly! 😍", timestamp = "4h ago", likesCount = 19)
                )
            ),
            Video(
                id = "video_3",
                videoUrl = "https://www.w3schools.com/html/mov_bbb.mp4",
                creatorName = "Chef Mario",
                creatorHandle = "chef_mario",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1583394838336-acd977736f90?w=100&auto=format&fit=crop&q=60",
                caption = "Secrets to the perfect homemade pizza crust 🍕 Quick tutorial! Let me know if you want the full recipe. #pizza #cooking #recipe #foodie #chef",
                musicName = "Italian Mandolin - Traditional",
                likesCount = 312000,
                commentsCount = 2931,
                sharesCount = 28400,
                comments = listOf(
                    Comment(username = "food_lover", avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=100", text = "Tried this tonight and it actually worked! Best crust ever.", timestamp = "1h ago", likesCount = 142),
                    Comment(username = "baker_bob", avatarUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=100", text = "A bit more yeast might help with the bubble structure, but looks delicious!", timestamp = "8h ago", likesCount = 53)
                )
            ),
            Video(
                id = "video_4",
                videoUrl = "https://raw.githubusercontent.com/intel-iot-devkit/sample-videos/master/one-by-one-person-detection.mp4",
                creatorName = "Travel Bug",
                creatorHandle = "travel_bug",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100&auto=format&fit=crop&q=60",
                caption = "Cruising down the Amalfi Coast in Italy! 🌊 Dreaming of summer. Tag someone you want to go here with! #travel #italy #amalfi #summer #roadtrip",
                musicName = "Summer Vibes - ChillMix",
                likesCount = 256100,
                commentsCount = 1754,
                sharesCount = 9840,
                comments = listOf(
                    Comment(username = "bella_ciao", avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=100", text = "Italy is always a good idea! 🇮🇹", timestamp = "30m ago", likesCount = 4),
                    Comment(username = "vacay_mode", avatarUrl = "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?w=100", text = "Oh my goodness, take me back!", timestamp = "6h ago", likesCount = 11)
                )
            ),
            Video(
                id = "video_5",
                videoUrl = "https://raw.githubusercontent.com/intel-iot-devkit/sample-videos/master/people-detection.mp4",
                creatorName = "Cute Animal Club",
                creatorHandle = "cute_animals",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1546182990-dffeafbe841d?w=100&auto=format&fit=crop&q=60",
                caption = "When you realize it's Monday tomorrow... 🦥💤 Relatable much? Tag a friend who is always sleepy. #cute #animals #sloth #funny #lazy",
                musicName = "Sleepy Time - Lullaby",
                likesCount = 589000,
                commentsCount = 9845,
                sharesCount = 74300,
                comments = listOf(
                    Comment(username = "sleepy_head", avatarUrl = "https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?w=100", text = "This is literally me right now in bed.", timestamp = "1h ago", likesCount = 389),
                    Comment(username = "funny_girl", avatarUrl = "https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?w=100", text = "I am in this video and I do not like it 😂", timestamp = "3h ago", likesCount = 672)
                )
            )
        )
        _videos.value = initialVideos
    }

    fun toggleLike(videoId: String) {
        _videos.update { currentList ->
            currentList.map { video ->
                if (video.id == videoId) {
                    val newLiked = !video.isLiked
                    val diff = if (newLiked) 1 else -1
                    video.copy(
                        isLiked = newLiked,
                        likesCount = video.likesCount + diff
                    )
                } else {
                    video
                }
            }
        }
    }

    fun toggleFollow(videoId: String) {
        _videos.update { currentList ->
            val targetVideo = currentList.find { it.id == videoId } ?: return@update currentList
            val targetHandle = targetVideo.creatorHandle
            currentList.map { video ->
                if (video.creatorHandle == targetHandle) {
                    video.copy(isFollowed = !video.isFollowed)
                } else {
                    video
                }
            }
        }
    }

    fun addComment(videoId: String, commentText: String) {
        if (commentText.trim().isEmpty()) return
        val newComment = Comment(
            username = "me_myself",
            avatarUrl = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?w=100",
            text = commentText,
            timestamp = "Just now"
        )
        _videos.update { currentList ->
            currentList.map { video ->
                if (video.id == videoId) {
                    video.copy(
                        comments = listOf(newComment) + video.comments,
                        commentsCount = video.commentsCount + 1
                    )
                } else {
                    video
                }
            }
        }
    }

    fun toggleCommentLike(videoId: String, commentId: String) {
        _videos.update { currentList ->
            currentList.map { video ->
                if (video.id == videoId) {
                    val updatedComments = video.comments.map { comment ->
                        if (comment.id == commentId) {
                            val newLiked = !comment.isLiked
                            val diff = if (newLiked) 1 else -1
                            comment.copy(
                                isLiked = newLiked,
                                likesCount = comment.likesCount + diff
                            )
                        } else {
                            comment
                        }
                    }
                    video.copy(comments = updatedComments)
                } else {
                    video
                }
            }
        }
    }

    fun addNewVideo(videoUrl: String, caption: String) {
        val newVideo = Video(
            id = UUID.randomUUID().toString(),
            videoUrl = videoUrl,
            creatorName = "Myself",
            creatorHandle = "me_myself",
            creatorAvatarUrl = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?w=100",
            caption = caption,
            musicName = "Original Sound - me_myself",
            likesCount = 0,
            commentsCount = 0,
            sharesCount = 0,
            isLiked = false,
            isFollowed = false,
            comments = emptyList()
        )
        _videos.update { currentList ->
            listOf(newVideo) + currentList
        }
    }
}
