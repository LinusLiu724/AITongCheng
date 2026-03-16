package com.liuz.aitongcheng.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 文章数据库实体
 */
@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val author: String,
    val publishTime: String,
    val coverImage: String?,
    val readCount: Int,
    val url: String,
    val cachedAt: Long = System.currentTimeMillis()
)
