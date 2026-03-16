package com.liuz.aitongcheng.presentation.article.effect

/**
 * 文章详情副作用
 */
sealed class ArticleDetailEffect {
    /**
     * 返回上一页
     */
    data object NavigateBack : ArticleDetailEffect()

    /**
     * 分享文章
     */
    data class ShareArticle(val title: String, val url: String) : ArticleDetailEffect()

    /**
     * 在浏览器中打开
     */
    data class OpenInBrowser(val url: String) : ArticleDetailEffect()

    /**
     * 显示错误提示
     */
    data class ShowError(val message: String) : ArticleDetailEffect()
}
