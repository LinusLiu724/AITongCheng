package com.liuz.aitongcheng.presentation.profile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.liuz.aitongcheng.presentation.profile.effect.ProfileEffect
import com.liuz.aitongcheng.presentation.profile.intent.ProfileIntent
import com.liuz.aitongcheng.presentation.profile.state.ProfileState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 个人中心ViewModel
 */
class ProfileViewModel : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val _effect = Channel<ProfileEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        handleIntent(ProfileIntent.LoadUserInfo)
    }

    /**
     * 处理意图
     */
    fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.LoadUserInfo -> loadUserInfo()
            is ProfileIntent.ClickSettings -> navigateToSettings()
            is ProfileIntent.ClickAbout -> navigateToAbout()
            is ProfileIntent.ClickFeedback -> navigateToFeedback()
            is ProfileIntent.ClickPrivacyPolicy -> navigateToPrivacyPolicy()
            is ProfileIntent.ClickUserAgreement -> navigateToUserAgreement()
        }
    }

    /**
     * 加载用户信息
     */
    private fun loadUserInfo() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            // 模拟加载用户信息
            // 实际项目中应该从本地存储或服务器获取
            _state.update {
                it.copy(
                    isLoading = false,
                    userName = "爱同城用户",
                    userBio = "分享技术，传递知识",
                    articleCount = 128,
                    videoCount = 56,
                    favoriteCount = 234
                )
            }
        }
    }

    /**
     * 导航到设置页面
     */
    private fun navigateToSettings() {
        viewModelScope.launch {
            _effect.send(ProfileEffect.NavigateToSettings)
        }
    }

    /**
     * 导航到关于页面
     */
    private fun navigateToAbout() {
        viewModelScope.launch {
            _effect.send(ProfileEffect.NavigateToAbout)
        }
    }

    /**
     * 导航到反馈页面
     */
    private fun navigateToFeedback() {
        viewModelScope.launch {
            _effect.send(ProfileEffect.NavigateToFeedback)
        }
    }

    /**
     * 导航到隐私政策页面
     */
    private fun navigateToPrivacyPolicy() {
        viewModelScope.launch {
            _effect.send(ProfileEffect.NavigateToPrivacyPolicy)
        }
    }

    /**
     * 导航到用户协议页面
     */
    private fun navigateToUserAgreement() {
        viewModelScope.launch {
            _effect.send(ProfileEffect.NavigateToUserAgreement)
        }
    }
    
    /**
     * ViewModel Factory
     */
    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProfileViewModel() as T
            }
        }
    }
}
