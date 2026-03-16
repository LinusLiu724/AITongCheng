package com.liuz.aitongcheng.presentation.article.state

import com.liuz.aitongcheng.domain.model.Article

/**
 * 文章详情状态
 */
data class ArticleDetailState(
    val isLoading: Boolean = false,
    val article: Article? = null,
    val error: String? = null
)
