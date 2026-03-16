package com.liuz.aitongcheng.data.remote.api

import com.liuz.aitongcheng.data.remote.dto.VideoDto
import com.liuz.aitongcheng.data.remote.dto.VideoListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 视频API接口
 * 注意：这是模拟API接口，实际使用时需要替换为真实的百度网盘API
 */
interface VideoApi {
    @GET("api/videos")
    suspend fun getVideos(
        @Query("page") page: Int,
        @Query("page_size") pageSize: Int
    ): VideoListResponseDto

    @GET("api/videos/{id}")
    suspend fun getVideoDetail(
        @Path("id") videoId: String
    ): VideoDto
}
