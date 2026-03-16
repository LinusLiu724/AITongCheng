package com.liuz.aitongcheng.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * 文章DTO
 */
data class ArticleDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("summary")
    val summary: String,
    @SerializedName("content")
    val content: String,
    @SerializedName("author")
    val author: String,
    @SerializedName("publish_time")
    val publishTime: String,
    @SerializedName("cover_image")
    val coverImage: String?,
    @SerializedName("read_count")
    val readCount: Int,
    @SerializedName("url")
    val url: String
)

/**
 * 文章列表响应DTO
 */
data class ArticleListResponseDto(
    @SerializedName("articles")
    val articles: List<ArticleDto>,
    @SerializedName("has_more")
    val hasMore: Boolean,
    @SerializedName("next_page")
    val nextPage: Int?
)
