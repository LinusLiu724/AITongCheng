package com.liuz.aitongcheng.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * 视频DTO
 */
data class VideoDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("thumbnail_url")
    val thumbnailUrl: String?,
    @SerializedName("video_url")
    val videoUrl: String,
    @SerializedName("duration")
    val duration: Long,
    @SerializedName("upload_time")
    val uploadTime: String,
    @SerializedName("file_size")
    val fileSize: Long
)

/**
 * 视频列表响应DTO
 */
data class VideoListResponseDto(
    @SerializedName("videos")
    val videos: List<VideoDto>,
    @SerializedName("has_more")
    val hasMore: Boolean,
    @SerializedName("next_page")
    val nextPage: Int?
)
