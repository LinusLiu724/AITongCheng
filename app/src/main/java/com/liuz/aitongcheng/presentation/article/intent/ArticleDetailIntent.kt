package com.liuz.aitongcheng.presentation.article.intent

/**
 * 文章详情意图
 */
sealed class ArticleDetailIntent {
    /**
     * 加载文章详情
     */
    data class LoadArticleDetail(val articleId: String) : ArticleDetailIntent()

    /**
     * 返回上一页
     */
    data object NavigateBack : ArticleDetailIntent()

    /**
     * 分享文章
     */
    data object ShareArticle : ArticleDetailIntent()

    /**
     * 在浏览器中打开
     */
    data object OpenInBrowser : ArticleDetailIntent()
}
