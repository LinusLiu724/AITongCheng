package com.liuz.aitongcheng.presentation.video.effect

/**
 * 视频列表副作用
 */
sealed class VideoListEffect {
    /**
     * 导航到视频播放
     */
    data class NavigateToVideoPlayer(val videoId: String) : VideoListEffect()

    /**
     * 显示错误提示
     */
    data class ShowError(val message: String) : VideoListEffect()

    /**
     * 显示成功提示
     */
    data class ShowSuccess(val message: String) : VideoListEffect()
}
