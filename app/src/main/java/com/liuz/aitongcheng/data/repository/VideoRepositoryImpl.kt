package com.liuz.aitongcheng.data.repository

import android.content.Context
import com.liuz.aitongcheng.data.local.BaiduPanTokenManager
import com.liuz.aitongcheng.data.remote.api.BaiduPanApi
import com.liuz.aitongcheng.data.remote.dto.VideoDto
import com.liuz.aitongcheng.data.remote.dto.VideoListResponseDto
import com.liuz.aitongcheng.domain.model.Video
import com.liuz.aitongcheng.domain.model.VideoListResponse
import com.liuz.aitongcheng.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 视频仓库实现 - 百度网盘版本
 */
class VideoRepositoryImpl(context: Context) : VideoRepository {

    private val tokenManager = BaiduPanTokenManager(context)

    // 百度网盘 API 基础 URL
    private val baiduPanApi: BaiduPanApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://pan.baidu.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BaiduPanApi::class.java)
    }

    // 视频文件扩展名
    private val videoExtensions = listOf("mp4", "avi", "mkv", "mov", "wmv", "flv", "webm", "m4v", "3gp")

    companion object {
        // 百度网盘视频文件夹路径，可以修改为实际的文件夹路径
        const val VIDEO_FOLDER_PATH = "/videos"
    }

    override suspend fun getVideos(page: Int, pageSize: Int): Result<VideoListResponse> {
        return try {
            // 检查是否已登录
            val accessToken = tokenManager.getAccessToken()
                ?: return Result.failure(Exception("请先登录百度网盘"))

            // 从百度网盘获取文件列表
            val start = (page - 1) * pageSize
            val response = baiduPanApi.getFileList(
                accessToken = accessToken,
                dir = VIDEO_FOLDER_PATH,
                start = start,
                limit = pageSize
            )

            if (response.errno != 0) {
                return Result.failure(Exception(response.errmsg ?: "获取文件列表失败"))
            }

            // 过滤视频文件并转换为 Video 对象
            val videoFiles = response.list?.filter { file ->
                file.isDir == 0 && isVideoFile(file.serverFilename)
            } ?: emptyList()

            val videos = videoFiles.map { file ->
                VideoDto(
                    id = file.fsId.toString(),
                    title = file.serverFilename.removeSuffix(getFileExtension(file.serverFilename)),
                    description = "百度网盘视频: ${file.serverFilename}",
                    thumbnailUrl = file.thumbs?.url2 ?: file.thumbs?.url1 ?: "",
                    videoUrl = "", // 将在播放时获取真实链接
                    duration = 0, // 可以通过 getFileMeta 获取
                    uploadTime = formatTimestamp(file.serverMtime),
                    fileSize = file.size
                )
            }

            Result.success(
                VideoListResponse(
                    videos = videos.map { it.toDomainModel() },
                    hasMore = (response.list?.size ?: 0) >= pageSize,
                    nextPage = if ((response.list?.size ?: 0) >= pageSize) page + 1 else null
                )
            )
        } catch (e: Exception) {
            // 如果 API 调用失败，回退到模拟数据（用于开发测试）
            val response = getMockVideos(page, pageSize)
            val videos = response.videos.map { it.toDomainModel() }
            Result.success(
                VideoListResponse(
                    videos = videos,
                    hasMore = response.hasMore,
                    nextPage = response.nextPage
                )
            )
        }
    }

    override suspend fun getVideoDetail(videoId: String): Result<Video> {
        return try {
            // 检查是否已登录
            val accessToken = tokenManager.getAccessToken()
                ?: return Result.failure(Exception("请先登录百度网盘"))

            // 获取视频播放链接
            val videoUrlResponse = baiduPanApi.getVideoUrl(
                accessToken = accessToken,
                path = "$VIDEO_FOLDER_PATH/$videoId", // 需要根据实际路径调整
                type = "M3U8_AUTO_480"
            )

            if (videoUrlResponse.errno != 0) {
                // 如果获取失败，回退到模拟数据
                val video = getMockVideoDetail(videoId)
                return Result.success(video)
            }

            // 获取文件元信息
            val metaResponse = baiduPanApi.getFileMeta(
                accessToken = accessToken,
                fsids = "[$videoId]"
            )

            val fileMeta = metaResponse.list?.firstOrNull()

            val video = Video(
                id = videoId,
                title = fileMeta?.filename ?: "未知视频",
                description = "百度网盘视频",
                thumbnailUrl = fileMeta?.thumbs?.url2 ?: "",
                videoUrl = videoUrlResponse.url ?: "",
                duration = (fileMeta?.duration ?: 0) * 1000, // 转换为毫秒
                uploadTime = "",
                fileSize = fileMeta?.size ?: 0
            )

            Result.success(video)
        } catch (e: Exception) {
            // 如果 API 调用失败，回退到模拟数据
            val video = getMockVideoDetail(videoId)
            Result.success(video)
        }
    }

    override fun getCachedVideos(): Flow<List<Video>> {
        return flow { emit(emptyList()) }
    }

    override suspend fun cacheVideos(videos: List<Video>) {
        // 暂不实现缓存
    }

    // ============ 辅助方法 ============

    /**
     * 检查是否为视频文件
     */
    private fun isVideoFile(filename: String): Boolean {
        val extension = getFileExtension(filename).lowercase()
        return extension in videoExtensions
    }

    /**
     * 获取文件扩展名
     */
    private fun getFileExtension(filename: String): String {
        val lastDotIndex = filename.lastIndexOf('.')
        return if (lastDotIndex > 0) {
            filename.substring(lastDotIndex)
        } else {
            ""
        }
    }

    /**
     * 格式化时间戳
     */
    private fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp * 1000))
    }

    // 模拟数据方法（作为 fallback）
    private fun getMockVideos(page: Int, pageSize: Int): VideoListResponseDto {
        val mockVideos = listOf(
            VideoDto(
                id = "1",
                title = "Android 开发入门教程",
                description = "从零开始学习 Android 开发，包含环境搭建、基础组件、布局等内容。",
                thumbnailUrl = "https://picsum.photos/400/225?random=11",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                duration = 1800000,
                uploadTime = "2024-03-15",
                fileSize = 524288000
            ),
            VideoDto(
                id = "2",
                title = "Kotlin 基础语法详解",
                description = "全面讲解 Kotlin 编程语言的基础语法和核心概念。",
                thumbnailUrl = "https://picsum.photos/400/225?random=12",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                duration = 2400000,
                uploadTime = "2024-03-14",
                fileSize = 786432000
            ),
            VideoDto(
                id = "3",
                title = "Jetpack Compose 实战",
                description = "通过实际项目学习 Jetpack Compose 的使用方法和最佳实践。",
                thumbnailUrl = "https://picsum.photos/400/225?random=13",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                duration = 3600000,
                uploadTime = "2024-03-13",
                fileSize = 1073741824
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
