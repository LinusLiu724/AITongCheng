package com.liuz.aitongcheng.presentation.article.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.liuz.aitongcheng.data.repository.ArticleRepositoryImpl
import com.liuz.aitongcheng.domain.repository.ArticleRepository
import com.liuz.aitongcheng.presentation.article.effect.ArticleListEffect
import com.liuz.aitongcheng.presentation.article.intent.ArticleListIntent
import com.liuz.aitongcheng.presentation.article.state.ArticleListState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 文章列表ViewModel
 */
class ArticleListViewModel(
    private val articleRepository: ArticleRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ArticleListState())
    val state: StateFlow<ArticleListState> = _state.asStateFlow()

    private val _effect = Channel<ArticleListEffect>()
    val effect = _effect.receiveAsFlow()

    private val pageSize = 10

    init {
        handleIntent(ArticleListIntent.LoadArticles)
    }

    /**
     * 处理意图
     */
    fun handleIntent(intent: ArticleListIntent) {
        when (intent) {
            is ArticleListIntent.LoadArticles -> loadArticles()
            is ArticleListIntent.RefreshArticles -> refreshArticles()
            is ArticleListIntent.LoadMoreArticles -> loadMoreArticles()
            is ArticleListIntent.ArticleClicked -> navigateToDetail(intent.articleId)
            is ArticleListIntent.SearchArticles -> searchArticles(intent.query)
            is ArticleListIntent.ClearSearch -> clearSearch()
            is ArticleListIntent.RetryLoad -> retryLoad()
        }
    }

    /**
     * 加载文章列表
     */
    private fun loadArticles() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            articleRepository.getArticles(1, pageSize)
                .onSuccess { response ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            articles = response.articles,
                            hasMore = response.hasMore,
                            currentPage = 1,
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
                    sendEffect(ArticleListEffect.ShowError(error.message ?: "加载失败"))
                }
        }
    }

    /**
     * 刷新文章列表
     */
    private fun refreshArticles() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true) }

            val page = if (_state.value.isSearchMode) {
                articleRepository.searchArticles(_state.value.searchQuery, 1)
            } else {
                articleRepository.getArticles(1, pageSize)
            }

            page.onSuccess { response ->
                _state.update {
                    it.copy(
                        isRefreshing = false,
                        articles = response.articles,
                        hasMore = response.hasMore,
                        currentPage = 1,
                        error = null
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isRefreshing = false,
                        error = error.message ?: "刷新失败"
                    )
                }
                sendEffect(ArticleListEffect.ShowError(error.message ?: "刷新失败"))
            }
        }
    }

    /**
     * 加载更多文章
     */
    private fun loadMoreArticles() {
        if (_state.value.isLoadingMore || !_state.value.hasMore) return

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }

            val nextPage = _state.value.currentPage + 1

            val result = if (_state.value.isSearchMode) {
                articleRepository.searchArticles(_state.value.searchQuery, nextPage)
            } else {
                articleRepository.getArticles(nextPage, pageSize)
            }

            result.onSuccess { response ->
                _state.update {
                    it.copy(
                        isLoadingMore = false,
                        articles = it.articles + response.articles,
                        hasMore = response.hasMore,
                        currentPage = nextPage,
                        error = null
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isLoadingMore = false,
                        error = error.message ?: "加载更多失败"
                    )
                }
                sendEffect(ArticleListEffect.ShowError(error.message ?: "加载更多失败"))
            }
        }
    }

    /**
     * 搜索文章
     */
    private fun searchArticles(query: String) {
        if (query.isBlank()) {
            clearSearch()
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    searchQuery = query,
                    isSearchMode = true,
                    error = null
                )
            }

            articleRepository.searchArticles(query, 1)
                .onSuccess { response ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            articles = response.articles,
                            hasMore = response.hasMore,
                            currentPage = 1,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "搜索失败"
                        )
                    }
                    sendEffect(ArticleListEffect.ShowError(error.message ?: "搜索失败"))
                }
        }
    }

    /**
     * 清除搜索
     */
    private fun clearSearch() {
        _state.update {
            it.copy(
                searchQuery = "",
                isSearchMode = false
            )
        }
        loadArticles()
    }

    /**
     * 重试加载
     */
    private fun retryLoad() {
        if (_state.value.isSearchMode) {
            searchArticles(_state.value.searchQuery)
        } else {
            loadArticles()
        }
    }

    /**
     * 导航到详情页
     */
    private fun navigateToDetail(articleId: String) {
        viewModelScope.launch {
            _effect.send(ArticleListEffect.NavigateToArticleDetail(articleId))
        }
    }

    /**
     * 发送副作用
     */
    private fun sendEffect(effect: ArticleListEffect) {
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
                return ArticleListViewModel(ArticleRepositoryImpl()) as T
            }
        }
    }
}
