package com.liuz.aitongcheng.presentation.article.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.liuz.aitongcheng.data.repository.ArticleRepositoryImpl
import com.liuz.aitongcheng.domain.repository.ArticleRepository
import com.liuz.aitongcheng.presentation.article.effect.ArticleDetailEffect
import com.liuz.aitongcheng.presentation.article.intent.ArticleDetailIntent
import com.liuz.aitongcheng.presentation.article.state.ArticleDetailState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 文章详情ViewModel
 */
class ArticleDetailViewModel(
    private val articleRepository: ArticleRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ArticleDetailState())
    val state: StateFlow<ArticleDetailState> = _state.asStateFlow()

    private val _effect = Channel<ArticleDetailEffect>()
    val effect = _effect.receiveAsFlow()

    private var currentArticleId: String? = null

    /**
     * 处理意图
     */
    fun handleIntent(intent: ArticleDetailIntent) {
        when (intent) {
            is ArticleDetailIntent.LoadArticleDetail -> loadArticleDetail(intent.articleId)
            is ArticleDetailIntent.NavigateBack -> navigateBack()
            is ArticleDetailIntent.ShareArticle -> shareArticle()
            is ArticleDetailIntent.OpenInBrowser -> openInBrowser()
        }
    }

    /**
     * 加载文章详情
     */
    private fun loadArticleDetail(articleId: String) {
        currentArticleId = articleId
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            articleRepository.getArticleDetail(articleId)
                .onSuccess { article ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            article = article,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "加载失败"
                        )
                    }
                    sendEffect(ArticleDetailEffect.ShowError(error.message ?: "加载失败"))
                }
        }
    }

    /**
     * 返回上一页
     */
    private fun navigateBack() {
        viewModelScope.launch {
            _effect.send(ArticleDetailEffect.NavigateBack)
        }
    }

    /**
     * 分享文章
     */
    private fun shareArticle() {
        val article = _state.value.article ?: return
        viewModelScope.launch {
            _effect.send(ArticleDetailEffect.ShareArticle(article.title, article.url))
        }
    }

    /**
     * 在浏览器中打开
     */
    private fun openInBrowser() {
        val article = _state.value.article ?: return
        viewModelScope.launch {
            _effect.send(ArticleDetailEffect.OpenInBrowser(article.url))
        }
    }

    /**
     * 发送副作用
     */
    private fun sendEffect(effect: ArticleDetailEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
    
    /**
     * ViewModel Factory
     */
    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ArticleDetailViewModel(ArticleRepositoryImpl()) as T
            }
        }
    }
}
