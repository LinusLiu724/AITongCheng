package com.liuz.aitongcheng.data.remote.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * 百度网盘 API 接口
 * 文档: https://pan.baidu.com/union/doc/
 */
interface BaiduPanApi {

    /**
     * 获取文件列表
     * @param accessToken 访问令牌
     * @param dir 目录路径，根目录为 "/"
     * @param order 排序方式：time(修改时间), name(文件名), size(文件大小)
     * @param desc 是否降序
     * @param start 起始位置
     * @param limit 返回条目数量
     * @param web 是否返回web端路径
     */
    @GET("rest/2.0/xpan/file")
    suspend fun getFileList(
        @Query("access_token") accessToken: String,
        @Query("dir") dir: String = "/",
        @Query("order") order: String = "time",
        @Query("desc") desc: Int = 1,
        @Query("start") start: Int = 0,
        @Query("limit") limit: Int = 100,
        @Query("web") web: String = "web",
        @Query("method") method: String = "list"
    ): BaiduPanFileListResponse

    /**
     * 获取视频文件的播放链接
     * @param accessToken 访问令牌
     * @param path 文件路径
     * @param type 播放类型：M3U8_AUTO_480(480P), M3U8_AUTO_720(720P), M3U8_AUTO_1080(1080P)
     */
    @GET("rest/2.0/xpan/file")
    suspend fun getVideoUrl(
        @Query("access_token") accessToken: String,
        @Query("path") path: String,
        @Query("type") type: String = "M3U8_AUTO_480",
        @Query("method") method: String = "streaming"
    ): BaiduPanVideoUrlResponse

    /**
     * 获取文件元信息
     */
    @GET("rest/2.0/xpan/multimedia")
    suspend fun getFileMeta(
        @Query("access_token") accessToken: String,
        @Query("fsids") fsids: String,
        @Query("method") method: String = "filemetas",
        @Query("thumb") thumb: Int = 1,
        @Query("dlink") dlink: Int = 1
    ): BaiduPanFileMetaResponse
}

// ============ 数据类定义 ============

/**
 * 文件列表响应
 */
data class BaiduPanFileListResponse(
    @SerializedName("errno") val errno: Int,
    @SerializedName("errmsg") val errmsg: String?,
    @SerializedName("list") val list: List<BaiduPanFileItem>?
)

/**
 * 文件项
 */
data class BaiduPanFileItem(
    @SerializedName("fs_id") val fsId: Long,
    @SerializedName("path") val path: String,
    @SerializedName("server_filename") val serverFilename: String,
    @SerializedName("size") val size: Long,
    @SerializedName("server_mtime") val serverMtime: Long,
    @SerializedName("server_ctime") val serverCtime: Long,
    @SerializedName("local_mtime") val localMtime: Long,
    @SerializedName("local_ctime") val localCtime: Long,
    @SerializedName("isdir") val isDir: Int,
    @SerializedName("category") val category: Int,
    @SerializedName("md5") val md5: String?,
    @SerializedName("dlink") val dlink: String?,
    @SerializedName("thumbs") val thumbs: BaiduPanThumbs?
)

/**
 * 缩略图信息
 */
data class BaiduPanThumbs(
    @SerializedName("url1") val url1: String?,
    @SerializedName("url2") val url2: String?,
    @SerializedName("url3") val url3: String?
)

/**
 * 视频播放链接响应
 */
data class BaiduPanVideoUrlResponse(
    @SerializedName("errno") val errno: Int,
    @SerializedName("errmsg") val errmsg: String?,
    @SerializedName("url") val url: String?,
    @SerializedName("expires") val expires: Long?
)

/**
 * 文件元信息响应
 */
data class BaiduPanFileMetaResponse(
    @SerializedName("errno") val errno: Int,
    @SerializedName("errmsg") val errmsg: String?,
    @SerializedName("list") val list: List<BaiduPanFileMeta>?
)

/**
 * 文件元信息
 */
data class BaiduPanFileMeta(
    @SerializedName("fs_id") val fsId: Long,
    @SerializedName("path") val path: String,
    @SerializedName("filename") val filename: String,
    @SerializedName("size") val size: Long,
    @SerializedName("md5") val md5: String?,
    @SerializedName("dlink") val dlink: String?,
    @SerializedName("thumbs") val thumbs: BaiduPanThumbs?,
    @SerializedName("duration") val duration: Long? // 视频时长（秒）
)
