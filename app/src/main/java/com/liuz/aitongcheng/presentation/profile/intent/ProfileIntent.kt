package com.liuz.aitongcheng.presentation.profile.intent

/**
 * 个人中心意图
 */
sealed class ProfileIntent {
    /**
     * 加载用户信息
     */
    data object LoadUserInfo : ProfileIntent()

    /**
     * 点击设置
     */
    data object ClickSettings : ProfileIntent()

    /**
     * 点击关于
     */
    data object ClickAbout : ProfileIntent()

    /**
     * 点击反馈
     */
    data object ClickFeedback : ProfileIntent()

    /**
     * 点击隐私政策
     */
    data object ClickPrivacyPolicy : ProfileIntent()

    /**
     * 点击用户协议
     */
    data object ClickUserAgreement : ProfileIntent()
}
