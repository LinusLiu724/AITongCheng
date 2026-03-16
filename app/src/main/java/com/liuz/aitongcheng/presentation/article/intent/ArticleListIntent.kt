package com.liuz.aitongcheng.presentation.article.intent

/**
 * 文章列表意图
 */
sealed class ArticleListIntent {
    /**
     * 加载文章列表
     */
    data object LoadArticles : ArticleListIntent()

    /**
     * 刷新文章列表
     */
    data object RefreshArticles : ArticleListIntent()

    /**
     * 加载更多文章
     */
    data object LoadMoreArticles : ArticleListIntent()

    /**
     * 点击文章
     */
    data class ArticleClicked(val articleId: String) : ArticleListIntent()

    /**
     * 搜索文章
     */
    data class SearchArticles(val query: String) : ArticleListIntent()

    /**
     * 清除搜索
     */
    data object ClearSearch : ArticleListIntent()

    /**
     * 重试加载
     */
    data object RetryLoad : ArticleListIntent()
}
