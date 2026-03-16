package com.liuz.aitongcheng.domain.repository

import com.liuz.aitongcheng.domain.model.Video
import com.liuz.aitongcheng.domain.model.VideoListResponse
import kotlinx.coroutines.flow.Flow

/**
 * 视频仓库接口
 */
interface VideoRepository {
    /**
     * 获取视频列表
     * @param page 页码
     * @param pageSize 每页数量
     * @return 视频列表响应
     */
    suspend fun getVideos(page: Int, pageSize: Int): Result<VideoListResponse>

    /**
     * 获取视频详情
     * @param videoId 视频ID
     * @return 视频详情
     */
    suspend fun getVideoDetail(videoId: String): Result<Video>

    /**
     * 获取本地缓存的视频列表
     */
    fun getCachedVideos(): Flow<List<Video>>

    /**
     * 缓存视频列表
     */
    suspend fun cacheVideos(videos: List<Video>)
}
