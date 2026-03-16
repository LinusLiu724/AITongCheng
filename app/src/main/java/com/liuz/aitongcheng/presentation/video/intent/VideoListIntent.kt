package com.liuz.aitongcheng.presentation.video.intent

/**
 * 视频列表意图
 */
sealed class VideoListIntent {
    /**
     * 加载视频列表
     */
    data object LoadVideos : VideoListIntent()

    /**
     * 刷新视频列表
     */
    data object RefreshVideos : VideoListIntent()

    /**
     * 加载更多视频
     */
    data object LoadMoreVideos : VideoListIntent()

    /**
     * 点击视频
     */
    data class VideoClicked(val videoId: String) : VideoListIntent()

    /**
     * 重试加载
     */
    data object RetryLoad : VideoListIntent()
}
