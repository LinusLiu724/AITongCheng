package com.liuz.aitongcheng.presentation.article.state

import com.liuz.aitongcheng.domain.model.Article

/**
 * 文章列表状态
 */
data class ArticleListState(
    val isLoading: Boolean = false,
    val articles: List<Article> = emptyList(),
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val currentPage: Int = 1,
    val error: String? = null,
    val searchQuery: String = "",
    val isSearchMode: Boolean = false
)
