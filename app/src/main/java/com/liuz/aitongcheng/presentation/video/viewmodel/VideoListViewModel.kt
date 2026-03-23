package com.liuz.aitongcheng.presentation.video.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.liuz.aitongcheng.data.repository.VideoRepositoryImpl
import com.liuz.aitongcheng.domain.repository.VideoRepository
import com.liuz.aitongcheng.presentation.video.effect.VideoListEffect
import com.liuz.aitongcheng.presentation.video.intent.VideoListIntent
import com.liuz.aitongcheng.presentation.video.state.VideoListState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 视频列表ViewModel
 */
class VideoListViewModel(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(VideoListState())
    val state: StateFlow<VideoListState> = _state.asStateFlow()

    private val _effect = Channel<VideoListEffect>()
    val effect = _effect.receiveAsFlow()

    private val pageSize = 12

    init {
        handleIntent(VideoListIntent.LoadVideos)
    }

    /**
     * 处理意图
     */
    fun handleIntent(intent: VideoListIntent) {
        when (intent) {
            is VideoListIntent.LoadVideos -> loadVideos()
            is VideoListIntent.RefreshVideos -> refreshVideos()
            is VideoListIntent.LoadMoreVideos -> loadMoreVideos()
            is VideoListIntent.VideoClicked -> navigateToPlayer(intent.videoId)
            is VideoListIntent.RetryLoad -> retryLoad()
        }
    }

    /**
     * 加载视频列表
     */
    private fun loadVideos() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            videoRepository.getVideos(1, pageSize)
                .onSuccess { response ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            videos = response.videos,
                            hasMore = response.hasMore,
                            currentPage = 1,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "加载失败"
                        )
                    }
                    sendEffect(VideoListEffect.ShowError(error.message ?: "加载失败"))
                }
        }
    }

    /**
     * 刷新视频列表
     */
    private fun refreshVideos() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true) }

            videoRepository.getVideos(1, pageSize)
                .onSuccess { response ->
                    _state.update {
                        it.copy(
                            isRefreshing = false,
                            videos = response.videos,
                            hasMore = response.hasMore,
                            currentPage = 1,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isRefreshing = false,
                            error = error.message ?: "刷新失败"
                        )
                    }
                    sendEffect(VideoListEffect.ShowError(error.message ?: "刷新失败"))
                }
        }
    }

    /**
     * 加载更多视频
     */
    private fun loadMoreVideos() {
        if (_state.value.isLoadingMore || !_state.value.hasMore) return

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }

            val nextPage = _state.value.currentPage + 1

            videoRepository.getVideos(nextPage, pageSize)
                .onSuccess { response ->
                    _state.update {
                        it.copy(
                            isLoadingMore = false,
                            videos = it.videos + response.videos,
                            hasMore = response.hasMore,
                            currentPage = nextPage,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoadingMore = false,
                            error = error.message ?: "加载更多失败"
                        )
                    }
                    sendEffect(VideoListEffect.ShowError(error.message ?: "加载更多失败"))
                }
        }
    }

    /**
     * 重试加载
     */
    private fun retryLoad() {
        loadVideos()
    }

    /**
     * 导航到播放器
     */
    private fun navigateToPlayer(videoId: String) {
        viewModelScope.launch {
            _effect.send(VideoListEffect.NavigateToVideoPlayer(videoId))
        }
    }

    /**
     * 发送副作用
     */
    private fun sendEffect(effect: VideoListEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
    
    /**
     * ViewModel Factory
     */
    companion object {
        fun createFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return VideoListViewModel(VideoRepositoryImpl(context.applicationContext)) as T
                }
            }
        }
    }
}
