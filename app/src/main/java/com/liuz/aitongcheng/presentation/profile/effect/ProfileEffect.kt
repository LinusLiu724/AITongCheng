package com.liuz.aitongcheng.presentation.profile.effect

/**
 * 个人中心副作用
 */
sealed class ProfileEffect {
    /**
     * 导航到设置页面
     */
    data object NavigateToSettings : ProfileEffect()

    /**
     * 导航到关于页面
     */
    data object NavigateToAbout : ProfileEffect()

    /**
     * 导航到反馈页面
     */
    data object NavigateToFeedback : ProfileEffect()

    /**
     * 导航到隐私政策页面
     */
    data object NavigateToPrivacyPolicy : ProfileEffect()

    /**
     * 导航到用户协议页面
     */
    data object NavigateToUserAgreement : ProfileEffect()

    /**
     * 显示错误提示
     */
    data class ShowError(val message: String) : ProfileEffect()
}
