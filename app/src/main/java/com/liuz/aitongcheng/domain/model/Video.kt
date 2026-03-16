package com.liuz.aitongcheng.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 视频数据模型
 */
@Parcelize
data class Video(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String?,
    val videoUrl: String,
    val duration: Long,
    val uploadTime: String,
    val fileSize: Long
) : Parcelable

/**
 * 视频列表响应
 */
data class VideoListResponse(
    val videos: List<Video>,
    val hasMore: Boolean,
    val nextPage: Int?
)
