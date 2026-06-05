package com.easetrack.wms.ticclone

import com.easetrack.wms.ticclone.data.TicTokViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TicTokViewModelTest {

    private lateinit var viewModel: TicTokViewModel

    @Before
    fun setUp() {
        viewModel = TicTokViewModel()
    }

    @Test
    fun testInitialVideosLoaded() {
        val videos = viewModel.videos.value
        assertEquals(5, videos.size)
        assertEquals("video_1", videos[0].id)
        assertEquals("alex_nature", videos[0].creatorHandle)
    }

    @Test
    fun testToggleLike() {
        val videosBefore = viewModel.videos.value
        val firstVideo = videosBefore[0]
        val initialLikes = firstVideo.likesCount
        assertFalse(firstVideo.isLiked)

        // Like the video
        viewModel.toggleLike(firstVideo.id)
        val videosAfterLike = viewModel.videos.value
        val likedVideo = videosAfterLike.first { it.id == firstVideo.id }
        assertTrue(likedVideo.isLiked)
        assertEquals(initialLikes + 1, likedVideo.likesCount)

        // Unlike the video
        viewModel.toggleLike(firstVideo.id)
        val videosAfterUnlike = viewModel.videos.value
        val unlikedVideo = videosAfterUnlike.first { it.id == firstVideo.id }
        assertFalse(unlikedVideo.isLiked)
        assertEquals(initialLikes, unlikedVideo.likesCount)
    }

    @Test
    fun testToggleFollow() {
        val videosBefore = viewModel.videos.value
        val firstVideo = videosBefore[0]
        assertFalse(firstVideo.isFollowed)

        // Follow the creator
        viewModel.toggleFollow(firstVideo.id)
        val videosAfterFollow = viewModel.videos.value
        val followedVideo = videosAfterFollow.first { it.id == firstVideo.id }
        assertTrue(followedVideo.isFollowed)

        // Unfollow the creator
        viewModel.toggleFollow(firstVideo.id)
        val videosAfterUnfollow = viewModel.videos.value
        val unfollowedVideo = videosAfterUnfollow.first { it.id == firstVideo.id }
        assertFalse(unfollowedVideo.isFollowed)
    }

    @Test
    fun testAddComment() {
        val videosBefore = viewModel.videos.value
        val targetVideo = videosBefore[1]
        val initialCommentsCount = targetVideo.commentsCount
        val commentText = "Test comment on gaming gear!"

        // Add a comment
        viewModel.addComment(targetVideo.id, commentText)
        val videosAfterComment = viewModel.videos.value
        val updatedVideo = videosAfterComment.first { it.id == targetVideo.id }
        assertEquals(initialCommentsCount + 1, updatedVideo.commentsCount)
        assertEquals(commentText, updatedVideo.comments[0].text)
        assertEquals("me_myself", updatedVideo.comments[0].username)
    }

    @Test
    fun testAddNewVideo() {
        val videosBefore = viewModel.videos.value
        val initialSize = videosBefore.size
        val newVideoUrl = "https://www.w3schools.com/html/movie.mp4"
        val newCaption = "A new vlog post! #first"

        // Post a new video
        viewModel.addNewVideo(newVideoUrl, newCaption)
        val videosAfterPost = viewModel.videos.value
        assertEquals(initialSize + 1, videosAfterPost.size)
        // Verify it was inserted at index 0
        assertEquals(newVideoUrl, videosAfterPost[0].videoUrl)
        assertEquals(newCaption, videosAfterPost[0].caption)
        assertEquals("me_myself", videosAfterPost[0].creatorHandle)
    }
}
