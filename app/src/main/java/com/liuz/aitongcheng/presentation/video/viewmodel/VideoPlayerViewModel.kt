package com.liuz.aitongcheng.presentation.video.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.liuz.aitongcheng.data.repository.VideoRepositoryImpl
import com.liuz.aitongcheng.domain.model.Video
import com.liuz.aitongcheng.domain.repository.VideoRepository

/**
 * 视频播放器ViewModel
 */
class VideoPlayerViewModel(
    private val videoRepository: VideoRepository
) : ViewModel() {

    /**
     * 获取视频详情
     */
    suspend fun getVideoDetail(videoId: String): Result<Video> {
        return videoRepository.getVideoDetail(videoId)
    }
    
    /**
     * ViewModel Factory
     */
    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return VideoPlayerViewModel(VideoRepositoryImpl()) as T
            }
        }
    }
}
