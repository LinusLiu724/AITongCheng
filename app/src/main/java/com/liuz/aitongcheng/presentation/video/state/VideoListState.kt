package com.liuz.aitongcheng.presentation.video.state

import com.liuz.aitongcheng.domain.model.Video

/**
 * 视频列表状态
 */
data class VideoListState(
    val isLoading: Boolean = false,
    val videos: List<Video> = emptyList(),
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val currentPage: Int = 1,
    val error: String? = null
)
