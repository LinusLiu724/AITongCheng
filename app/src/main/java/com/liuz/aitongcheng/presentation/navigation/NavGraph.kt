package com.liuz.aitongcheng.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.liuz.aitongcheng.presentation.article.screen.ArticleDetailScreen
import com.liuz.aitongcheng.presentation.main.screen.MainScreen
import com.liuz.aitongcheng.presentation.video.screen.VideoPlayerScreen

/**
 * 应用导航图
 */
@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        // 主页（包含底部导航）
        composable(Screen.Main.route) {
            MainScreen(
                onNavigateToArticleDetail = { articleId ->
                    navController.navigate(Screen.ArticleDetail.createRoute(articleId))
                },
                onNavigateToVideoPlayer = { videoId ->
                    navController.navigate(Screen.VideoPlayer.createRoute(videoId))
                }
            )
        }

        // 文章详情
        composable(
            route = Screen.ArticleDetail.route,
            arguments = listOf(
                navArgument("articleId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getString("articleId") ?: ""
            ArticleDetailScreen(
                articleId = articleId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 视频播放器
        composable(
            route = Screen.VideoPlayer.route,
            arguments = listOf(
                navArgument("videoId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getString("videoId") ?: ""
            VideoPlayerScreen(
                videoId = videoId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
