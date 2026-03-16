package com.liuz.aitongcheng.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 视频数据库实体
 */
@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String?,
    val videoUrl: String,
    val duration: Long,
    val uploadTime: String,
    val fileSize: Long,
    val cachedAt: Long = System.currentTimeMillis()
)
