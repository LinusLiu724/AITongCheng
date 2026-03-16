package com.liuz.aitongcheng.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person

/**
 * 屏幕路由
 */
sealed class Screen(val route: String) {
    /**
     * 主页
     */
    data object Main : Screen("main")

    /**
     * 文章列表
     */
    data object ArticleList : Screen("article_list")

    /**
     * 文章详情
     */
    data object ArticleDetail : Screen("article_detail/{articleId}") {
        fun createRoute(articleId: String) = "article_detail/$articleId"
    }

    /**
     * 视频列表
     */
    data object VideoList : Screen("video_list")

    /**
     * 视频播放器
     */
    data object VideoPlayer : Screen("video_player/{videoId}") {
        fun createRoute(videoId: String) = "video_player/$videoId"
    }

    /**
     * 个人中心
     */
    data object Profile : Screen("profile")
}

/**
 * 底部导航项
 */
sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    /**
     * 文章
     */
    data object Article : BottomNavItem(
        route = "article_tab",
        title = "文章",
        icon = Icons.Default.Home
    )

    /**
     * 视频
     */
    data object Video : BottomNavItem(
        route = "video_tab",
        title = "视频",
        icon = Icons.Default.Favorite
    )

    /**
     * 我的
     */
    data object Profile : BottomNavItem(
        route = "profile_tab",
        title = "我的",
        icon = Icons.Default.Person
    )
}
