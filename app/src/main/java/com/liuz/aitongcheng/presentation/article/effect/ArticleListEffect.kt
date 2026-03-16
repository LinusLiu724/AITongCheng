package com.liuz.aitongcheng.presentation.article.effect

/**
 * 文章列表副作用
 */
sealed class ArticleListEffect {
    /**
     * 导航到文章详情
     */
    data class NavigateToArticleDetail(val articleId: String) : ArticleListEffect()

    /**
     * 显示错误提示
     */
    data class ShowError(val message: String) : ArticleListEffect()

    /**
     * 显示成功提示
     */
    data class ShowSuccess(val message: String) : ArticleListEffect()
}
