package com.liuz.aitongcheng.domain.repository

import com.liuz.aitongcheng.domain.model.Article
import com.liuz.aitongcheng.domain.model.ArticleListResponse
import kotlinx.coroutines.flow.Flow

/**
 * 文章仓库接口
 */
interface ArticleRepository {
    /**
     * 获取文章列表
     * @param page 页码
     * @param pageSize 每页数量
     * @return 文章列表响应
     */
    suspend fun getArticles(page: Int, pageSize: Int): Result<ArticleListResponse>

    /**
     * 获取文章详情
     * @param articleId 文章ID
     * @return 文章详情
     */
    suspend fun getArticleDetail(articleId: String): Result<Article>

    /**
     * 搜索文章
     * @param keyword 关键词
     * @param page 页码
     * @return 搜索结果
     */
    suspend fun searchArticles(keyword: String, page: Int): Result<ArticleListResponse>

    /**
     * 获取本地缓存的文章列表
     */
    fun getCachedArticles(): Flow<List<Article>>

    /**
     * 缓存文章列表
     */
    suspend fun cacheArticles(articles: List<Article>)
}
