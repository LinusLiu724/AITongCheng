package com.liuz.aitongcheng.presentation.main.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.liuz.aitongcheng.presentation.article.screen.ArticleListScreen
import com.liuz.aitongcheng.presentation.navigation.BottomNavItem
import com.liuz.aitongcheng.presentation.profile.screen.ProfileScreen
import com.liuz.aitongcheng.presentation.video.screen.VideoListScreen

/**
 * 主页屏幕（包含底部导航）
 */
@Composable
fun MainScreen(
    onNavigateToArticleDetail: (String) -> Unit,
    onNavigateToVideoPlayer: (String) -> Unit
) {
    val navController = rememberNavController()
    val bottomNavItems = listOf(
        BottomNavItem.Article,
        BottomNavItem.Video,
        BottomNavItem.Profile
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                // 弹出到起始目的地，避免堆叠
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // 避免重复点击创建多个实例
                                launchSingleTop = true
                                // 恢复状态
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Article.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 文章标签页
            composable(BottomNavItem.Article.route) {
                ArticleListScreen(
                    onNavigateToDetail = onNavigateToArticleDetail
                )
            }

            // 视频标签页
            composable(BottomNavItem.Video.route) {
                VideoListScreen(
                    onNavigateToPlayer = onNavigateToVideoPlayer
                )
            }

            // 个人中心标签页
            composable(BottomNavItem.Profile.route) {
                ProfileScreen()
            }
        }
    }
}
