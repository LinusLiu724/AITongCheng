package com.liuz.aitongcheng.data.remote.api

import com.liuz.aitongcheng.data.remote.dto.ArticleDto
import com.liuz.aitongcheng.data.remote.dto.ArticleListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 文章API接口
 * 注意：这是模拟API接口，实际使用时需要替换为真实的CSDN API
 */
interface ArticleApi {
    @GET("api/articles")
    suspend fun getArticles(
        @Query("page") page: Int,
        @Query("page_size") pageSize: Int
    ): ArticleListResponseDto

    @GET("api/articles/{id}")
    suspend fun getArticleDetail(
        @Path("id") articleId: String
    ): ArticleDto

    @GET("api/articles/search")
    suspend fun searchArticles(
        @Query("keyword") keyword: String,
        @Query("page") page: Int
    ): ArticleListResponseDto
}
