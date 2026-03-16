package com.liuz.aitongcheng.presentation.profile.state

/**
 * 个人中心状态
 */
data class ProfileState(
    val isLoading: Boolean = false,
    val userName: String = "爱同城用户",
    val userAvatar: String? = null,
    val userBio: String = "分享技术，传递知识",
    val articleCount: Int = 0,
    val videoCount: Int = 0,
    val favoriteCount: Int = 0,
    val appVersion: String = "1.0.0"
)
