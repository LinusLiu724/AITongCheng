package com.liuz.aitongcheng.data.repository

import com.liuz.aitongcheng.data.remote.dto.VideoDto
import com.liuz.aitongcheng.data.remote.dto.VideoListResponseDto
import com.liuz.aitongcheng.domain.model.Video
import com.liuz.aitongcheng.domain.model.VideoListResponse
import com.liuz.aitongcheng.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * 视频仓库实现
 */
class VideoRepositoryImpl : VideoRepository {

    override suspend fun getVideos(page: Int, pageSize: Int): Result<VideoListResponse> {
        return try {
            val response = getMockVideos(page, pageSize)
            val videos = response.videos.map { it.toDomainModel() }
            
            Result.success(
                VideoListResponse(
                    videos = videos,
                    hasMore = response.hasMore,
                    nextPage = response.nextPage
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getVideoDetail(videoId: String): Result<Video> {
        return try {
            val video = getMockVideoDetail(videoId)
            Result.success(video)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCachedVideos(): Flow<List<Video>> {
        return flow { emit(emptyList()) }
    }

    override suspend fun cacheVideos(videos: List<Video>) {
        // 暂不实现缓存
    }

    // 模拟数据方法
    private fun getMockVideos(page: Int, pageSize: Int): VideoListResponseDto {
        val mockVideos = listOf(
            VideoDto(
                id = "1",
                title = "Android 开发入门教程",
                description = "从零开始学习 Android 开发，包含环境搭建、基础组件、布局等内容。",
                thumbnailUrl = "https://picsum.photos/400/225?random=11",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                duration = 1800000, // 30分钟
                uploadTime = "2024-03-15",
                fileSize = 524288000 // 500MB
            ),
            VideoDto(
                id = "2",
                title = "Kotlin 基础语法详解",
                description = "全面讲解 Kotlin 编程语言的基础语法和核心概念。",
                thumbnailUrl = "https://picsum.photos/400/225?random=12",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                duration = 2400000, // 40分钟
                uploadTime = "2024-03-14",
                fileSize = 786432000 // 750MB
            ),
            VideoDto(
                id = "3",
                title = "Jetpack Compose 实战",
                description = "通过实际项目学习 Jetpack Compose 的使用方法和最佳实践。",
                thumbnailUrl = "https://picsum.photos/400/225?random=13",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                duration = 3600000, // 60分钟
                uploadTime = "2024-03-13",
                fileSize = 1073741824 // 1GB
            ),
            VideoDto(
                id = "4",
                title = "Android 架构组件深度解析",
                description = "深入理解 ViewModel、LiveData、Room 等架构组件的原理和使用。",
                thumbnailUrl = "https://picsum.photos/400/225?random=14",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                duration = 2700000, // 45分钟
                uploadTime = "2024-03-12",
                fileSize = 629145600 // 600MB
            ),
            VideoDto(
                id = "5",
                title = "Android 性能优化实战",
                description = "学习如何优化 Android 应用的性能，提升用户体验。",
                thumbnailUrl = "https://picsum.photos/400/225?random=15",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                duration = 3000000, // 50分钟
                uploadTime = "2024-03-11",
                fileSize = 838860800 // 800MB
            ),
            VideoDto(
                id = "6",
                title = "Hilt 依赖注入完全指南",
                description = "掌握 Hilt 的使用方法，实现高效的依赖注入。",
                thumbnailUrl = "https://picsum.photos/400/225?random=16",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
                duration = 2100000, // 35分钟
                uploadTime = "2024-03-10",
                fileSize = 471859200 // 450MB
            ),
            VideoDto(
                id = "7",
                title = "Kotlin 协程并发编程",
                description = "学习使用 Kotlin 协程进行高效的并发编程。",
                thumbnailUrl = "https://picsum.photos/400/225?random=17",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
                duration = 3300000, // 55分钟
                uploadTime = "2024-03-09",
                fileSize = 943718400 // 900MB
            ),
            VideoDto(
                id = "8",
                title = "Android 网络编程最佳实践",
                description = "学习 Retrofit、OkHttp 等网络库的使用和最佳实践。",
                thumbnailUrl = "https://picsum.photos/400/225?random=18",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                duration = 2880000, // 48分钟
                uploadTime = "2024-03-08",
                fileSize = 692060672 // 660MB
            )
        )
        
        val startIndex = (page - 1) * pageSize
        val endIndex = minOf(startIndex + pageSize, mockVideos.size)
        
        return VideoListResponseDto(
            videos = if (startIndex < mockVideos.size) {
                mockVideos.subList(startIndex, endIndex)
            } else {
                emptyList()
            },
            hasMore = endIndex < mockVideos.size,
            nextPage = if (endIndex < mockVideos.size) page + 1 else null
        )
    }

    private fun getMockVideoDetail(videoId: String): Video {
        val allVideos = getMockVideos(1, 100).videos
        return allVideos.find { it.id == videoId }?.toDomainModel()
            ?: allVideos.first().toDomainModel()
    }

    // 数据转换方法
    private fun VideoDto.toDomainModel(): Video {
        return Video(
            id = id,
            title = title,
            description = description,
            thumbnailUrl = thumbnailUrl,
            videoUrl = videoUrl,
            duration = duration,
            uploadTime = uploadTime,
            fileSize = fileSize
        )
    }
}
