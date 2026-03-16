package com.liuz.aitongcheng.data.repository

import com.liuz.aitongcheng.data.remote.dto.ArticleDto
import com.liuz.aitongcheng.data.remote.dto.ArticleListResponseDto
import com.liuz.aitongcheng.domain.model.Article
import com.liuz.aitongcheng.domain.model.ArticleListResponse
import com.liuz.aitongcheng.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * 文章仓库实现
 */
class ArticleRepositoryImpl : ArticleRepository {

    override suspend fun getArticles(page: Int, pageSize: Int): Result<ArticleListResponse> {
        return try {
            val response = getMockArticles(page, pageSize)
            val articles = response.articles.map { it.toDomainModel() }
            
            Result.success(
                ArticleListResponse(
                    articles = articles,
                    hasMore = response.hasMore,
                    nextPage = response.nextPage
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getArticleDetail(articleId: String): Result<Article> {
        return try {
            val article = getMockArticleDetail(articleId)
            Result.success(article)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchArticles(keyword: String, page: Int): Result<ArticleListResponse> {
        return try {
            val response = getMockSearchResults(keyword, page)
            Result.success(
                ArticleListResponse(
                    articles = response.articles.map { it.toDomainModel() },
                    hasMore = response.hasMore,
                    nextPage = response.nextPage
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCachedArticles(): Flow<List<Article>> {
        return flow { emit(emptyList()) }
    }

    override suspend fun cacheArticles(articles: List<Article>) {
        // 暂不实现缓存
    }

    // 模拟数据方法
    private fun getMockArticles(page: Int, pageSize: Int): ArticleListResponseDto {
        val mockArticles = listOf(
            ArticleDto(
                id = "1",
                title = "Android Jetpack Compose 入门指南",
                summary = "Jetpack Compose 是 Android 的现代工具包，用于构建原生界面。本文将带你快速入门。",
                content = "Jetpack Compose 是 Android 的现代工具包，用于构建原生界面。",
                author = "技术达人",
                publishTime = "2024-03-15",
                coverImage = "https://picsum.photos/400/300?random=1",
                readCount = 12580,
                url = "https://blog.csdn.net/article/1"
            ),
            ArticleDto(
                id = "2",
                title = "Kotlin 协程深入理解",
                summary = "深入理解 Kotlin 协程的工作原理，掌握异步编程的最佳实践。",
                content = "Kotlin 协程是一种并发设计模式，可以在 Android 上简化异步执行的代码。",
                author = "Kotlin专家",
                publishTime = "2024-03-14",
                coverImage = "https://picsum.photos/400/300?random=2",
                readCount = 8920,
                url = "https://blog.csdn.net/article/2"
            ),
            ArticleDto(
                id = "3",
                title = "Android 性能优化实战",
                summary = "从内存、CPU、网络等多个维度，全面讲解 Android 应用性能优化技巧。",
                content = "性能优化是 Android 开发中的重要课题，直接影响用户体验。",
                author = "性能优化师",
                publishTime = "2024-03-13",
                coverImage = "https://picsum.photos/400/300?random=3",
                readCount = 15670,
                url = "https://blog.csdn.net/article/3"
            ),
            ArticleDto(
                id = "4",
                title = "MVVM 架构模式详解",
                summary = "深入理解 MVVM 架构模式，学习如何在 Android 项目中正确应用。",
                content = "MVVM（Model-View-ViewModel）是一种软件架构模式，在 Android 开发中广泛使用。",
                author = "架构师",
                publishTime = "2024-03-12",
                coverImage = "https://picsum.photos/400/300?random=4",
                readCount = 11230,
                url = "https://blog.csdn.net/article/4"
            ),
            ArticleDto(
                id = "5",
                title = "Room 数据库使用指南",
                summary = "学习如何使用 Room 在 Android 中进行本地数据持久化存储。",
                content = "Room 是 Android 官方提供的 ORM 库，简化了 SQLite 数据库的使用。",
                author = "数据库专家",
                publishTime = "2024-03-11",
                coverImage = "https://picsum.photos/400/300?random=5",
                readCount = 9876,
                url = "https://blog.csdn.net/article/5"
            ),
            ArticleDto(
                id = "6",
                title = "Hilt 依赖注入完全指南",
                summary = "掌握 Hilt 依赖注入框架，让 Android 开发更加高效。",
                content = "Hilt 是 Android 官方推荐的依赖注入库，基于 Dagger 构建。",
                author = "DI专家",
                publishTime = "2024-03-10",
                coverImage = "https://picsum.photos/400/300?random=6",
                readCount = 7654,
                url = "https://blog.csdn.net/article/6"
            )
        )
        
        val startIndex = (page - 1) * pageSize
        val endIndex = minOf(startIndex + pageSize, mockArticles.size)
        
        return ArticleListResponseDto(
            articles = if (startIndex < mockArticles.size) {
                mockArticles.subList(startIndex, endIndex)
            } else {
                emptyList()
            },
            hasMore = endIndex < mockArticles.size,
            nextPage = if (endIndex < mockArticles.size) page + 1 else null
        )
    }

    private fun getMockArticleDetail(articleId: String): Article {
        val allArticles = getMockArticles(1, 100).articles
        return allArticles.find { it.id == articleId }?.toDomainModel()
            ?: allArticles.first().toDomainModel()
    }

    private fun getMockSearchResults(keyword: String, page: Int): ArticleListResponseDto {
        val allArticles = getMockArticles(1, 100).articles
        val filtered = allArticles.filter { 
            it.title.contains(keyword, ignoreCase = true) ||
            it.summary.contains(keyword, ignoreCase = true)
        }
        
        return ArticleListResponseDto(
            articles = filtered,
            hasMore = false,
            nextPage = null
        )
    }

    // 数据转换方法
    private fun ArticleDto.toDomainModel(): Article {
        return Article(
            id = id,
            title = title,
            summary = summary,
            content = content,
            author = author,
            publishTime = publishTime,
            coverImage = coverImage,
            readCount = readCount,
            url = url
        )
    }
}
