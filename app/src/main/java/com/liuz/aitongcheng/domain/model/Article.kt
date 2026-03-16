package com.liuz.aitongcheng.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 文章数据模型
 */
@Parcelize
data class Article(
    val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val author: String,
    val publishTime: String,
    val coverImage: String?,
    val readCount: Int,
    val url: String
) : Parcelable

/**
 * 文章列表响应
 */
data class ArticleListResponse(
    val articles: List<Article>,
    val hasMore: Boolean,
    val nextPage: Int?
)
