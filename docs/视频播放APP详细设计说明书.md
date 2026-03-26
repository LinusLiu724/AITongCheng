# 视频播放 APP 详细设计说明书

## 1. 文档说明

- 文档名称：视频播放 APP 详细设计说明书
- 文档版本：V1.0
- 编写日期：2026-03-26
- 关联文档：[视频播放APP需求文档](/Users/liuz/Desktop/android/demo/AITongCheng/AiTongCheng/docs/视频播放APP需求文档.md)
- 适用范围：Android 客户端详细设计、开发实现、联调测试

## 2. 设计目标

本设计说明书基于当前需求文档和现有 Android 工程结构编写，目标是明确视频播放 APP 的客户端详细实现方案，重点覆盖以下内容：

- 明确系统分层、模块职责和调用关系
- 明确百度网盘视频读取与播放链路设计
- 明确页面结构、状态管理和导航设计
- 明确关键数据模型、接口使用方式和本地存储方案
- 明确异常处理、性能要求与测试要点

本系统中，视频文件由运营或管理员人工预先上传到百度网盘指定目录，APP 只负责授权、读取、展示和播放，不负责视频上传、保存或同步。

## 3. 系统概述

### 3.1 产品定位

视频播放 APP 是一个以视频内容浏览播放为主、文章阅读为辅的内容消费类应用。客户端通过百度网盘开放平台读取指定目录下的现有视频内容，并使用 Android 原生播放器能力完成在线播放。

### 3.2 业务范围

- 手机号登录
- 百度网盘授权
- 视频列表浏览
- 视频详情与在线播放
- 文章列表与详情展示
- 我的页面展示

### 3.3 设计原则

- 分层清晰：Presentation、Domain、Data 职责分离
- 状态单向流动：UI 仅消费状态并分发意图
- 接口可替换：仓库层屏蔽百度网盘接口细节
- 异常可恢复：网络失败、授权失效、空数据均可感知和重试
- 易扩展：便于后续增加收藏、历史记录、搜索和缓存能力

## 4. 技术架构设计

### 4.1 技术选型

| 层级 | 技术方案 | 说明 |
| --- | --- | --- |
| UI | Jetpack Compose | 构建声明式页面 |
| 导航 | Navigation Compose | 管理页面跳转 |
| 状态管理 | ViewModel + StateFlow + Channel | 管理界面状态和一次性事件 |
| 数据访问 | Repository | 统一封装数据来源 |
| 网络 | Retrofit + Gson | 调用百度网盘及文章接口 |
| 播放器 | AndroidX Media3 ExoPlayer | 视频解码与播放控制 |
| 本地存储 | SharedPreferences | 保存百度网盘 Access Token |
| 图片加载 | Coil | 加载视频缩略图与文章封面 |

### 4.2 整体分层

系统采用经典三层结构：

1. Presentation 层
   负责页面展示、交互处理、状态渲染、导航跳转。
2. Domain 层
   负责领域模型和仓库接口定义。
3. Data 层
   负责远程接口调用、本地存储、数据转换和仓库实现。

### 4.3 分层职责

#### 4.3.1 Presentation 层

- 页面文件位于 `presentation/*/screen`
- ViewModel 位于 `presentation/*/viewmodel`
- UI 状态位于 `presentation/*/state`
- 用户意图位于 `presentation/*/intent`
- 一次性事件位于 `presentation/*/effect`

#### 4.3.2 Domain 层

- 定义 `Video`、`Article` 等领域模型
- 定义 `VideoRepository`、`ArticleRepository` 等仓库接口

#### 4.3.3 Data 层

- `data/remote/api`：远程 API 定义
- `data/remote/dto`：网络数据模型
- `data/repository`：仓库实现
- `data/local`：Token、本地数据库、缓存

## 5. 目录与模块设计

### 5.1 核心目录结构

```text
app/src/main/java/com/liuz/aitongcheng/
├── data
│   ├── local
│   ├── remote
│   │   ├── api
│   │   └── dto
│   └── repository
├── domain
│   ├── model
│   └── repository
└── presentation
    ├── article
    ├── auth
    ├── main
    ├── navigation
    ├── profile
    └── video
```

### 5.2 模块划分

| 模块 | 职责 | 关键类 |
| --- | --- | --- |
| 启动与导航模块 | 统一管理首页、详情页、播放器跳转 | `NavGraph`、`Screen` |
| 首页模块 | 提供文章、视频、我的三栏导航 | `MainScreen` |
| 百度网盘授权模块 | 完成 OAuth2 授权入口和 Token 管理 | `BaiduPanAuthScreen`、`BaiduPanTokenManager` |
| 视频列表模块 | 拉取网盘视频、分页加载、网格展示 | `VideoListScreen`、`VideoListViewModel` |
| 视频播放模块 | 获取播放地址、初始化播放器、控制全屏 | `VideoPlayerScreen`、`VideoPlayerViewModel` |
| 文章模块 | 文章列表、搜索、详情展示 | `ArticleListScreen`、`ArticleDetailScreen` |
| 我的模块 | 展示用户信息、统计、设置入口 | `ProfileScreen` |

## 6. 运行架构设计

### 6.1 启动流程

1. APP 启动进入根导航容器
2. 默认加载主页面 `MainScreen`
3. 默认显示“文章”页签
4. 用户切换到底部导航的“视频”页签
5. 视频模块检查百度网盘授权状态
6. 若已授权则直接拉取视频列表，否则引导授权

### 6.2 视频播放主流程

1. 用户进入视频列表页
2. `VideoListViewModel` 分发 `LoadVideos`
3. `VideoRepository` 调用百度网盘文件列表接口
4. 仓库层过滤视频文件并转换成 `Video` 列表
5. 页面展示视频网格
6. 用户点击视频卡片
7. 跳转视频播放页并携带 `videoId`
8. `VideoPlayerViewModel` 根据 `videoId` 获取播放地址与元数据
9. 页面创建 `ExoPlayer`
10. `PlayerView` 绑定媒体资源并自动播放

### 6.3 文章浏览流程

1. 用户进入文章页签
2. 页面加载文章列表
3. 支持搜索与分页加载
4. 用户点击文章后跳转详情页
5. 页面展示文章正文内容

## 7. 页面详细设计

### 7.1 首页 MainScreen 设计

#### 7.1.1 页面职责

- 承载底部导航
- 统一切换文章、视频、我的三个主页面
- 维护子页面导航状态，避免重复创建

#### 7.1.2 交互设计

- 底部使用 `NavigationBar`
- 点击页签后通过 `popUpTo + launchSingleTop + restoreState` 复用状态
- 默认选中文章页签

#### 7.1.3 页面组成

- 底部导航栏
- `ArticleListScreen`
- `VideoListScreen`
- `ProfileScreen`

### 7.2 百度网盘授权页设计

#### 7.2.1 页面职责

- 为用户提供百度网盘登录和授权入口
- 引导用户完成 OAuth2 授权
- 为后续视频列表和播放功能提供 Access Token

#### 7.2.2 页面元素

- 标题栏
- 授权说明文案
- “登录百度网盘”按钮
- 授权提示信息

#### 7.2.3 授权流程设计

1. 用户点击“登录百度网盘”
2. 系统拼装 OAuth2 授权地址
3. 通过浏览器打开授权页面
4. 用户完成授权
5. 浏览器回调应用约定地址
6. 客户端解析 `authorization_code`
7. 客户端调用 Token 接口换取 `access_token`
8. `BaiduPanTokenManager` 保存 Token 与过期时间

#### 7.2.4 设计说明

- 当前工程已包含授权页面和本地 Token 管理器
- 授权回调处理页与换 Token 逻辑需要与服务端或开放平台配置联调完成

### 7.3 视频列表页设计

#### 7.3.1 页面职责

- 拉取百度网盘指定目录中的现有视频
- 将视频以双列网格形式展示
- 支持首屏加载、失败重试和分页加载
- 支持点击进入播放页

#### 7.3.2 页面布局

- 顶部标题栏：标题为“视频”
- 内容区：
  - 加载中态
  - 失败态
  - 空数据态
  - 视频网格列表
- 底部使用主页面统一导航栏

#### 7.3.3 视频卡片设计

- 封面图
- 居中播放图标
- 标题
- 时长
- 上传时间

#### 7.3.4 状态模型

当前视频列表状态模型如下：

```kotlin
data class VideoListState(
    val isLoading: Boolean = false,
    val videos: List<Video> = emptyList(),
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val currentPage: Int = 1,
    val error: String? = null
)
```

#### 7.3.5 意图设计

| Intent | 说明 |
| --- | --- |
| `LoadVideos` | 首次加载视频列表 |
| `RefreshVideos` | 刷新当前列表 |
| `LoadMoreVideos` | 上拉分页加载 |
| `VideoClicked(videoId)` | 点击视频，进入播放器 |
| `RetryLoad` | 失败后重试 |

#### 7.3.6 副作用设计

| Effect | 说明 |
| --- | --- |
| `NavigateToVideoPlayer(videoId)` | 导航到播放页 |
| `ShowError(message)` | 展示错误提示 |
| `ShowSuccess(message)` | 展示成功提示 |

#### 7.3.7 ViewModel 处理流程

1. 初始化触发 `LoadVideos`
2. 设置 `isLoading = true`
3. 调用 `videoRepository.getVideos(page, pageSize)`
4. 成功后更新 `videos`、`hasMore`、`currentPage`
5. 失败后更新 `error` 并发送 `ShowError`
6. 点击视频后发送 `NavigateToVideoPlayer`

#### 7.3.8 分页设计

- 默认页大小：12
- 触发条件：列表滚动到距离底部 6 个元素以内
- 防重复策略：
  - `isLoadingMore = true` 时不重复请求
  - `hasMore = false` 时不再触发分页

#### 7.3.9 异常处理

- 无 Token：提示用户先完成百度网盘授权
- 文件列表接口失败：展示失败页并提供重试
- 视频目录为空：展示空状态文案
- 非视频文件：由仓库层过滤，不进入 UI

### 7.4 视频播放页设计

#### 7.4.1 页面职责

- 根据 `videoId` 获取视频播放信息
- 初始化播放器
- 支持播放控制和全屏切换
- 展示视频标题与简介

#### 7.4.2 页面布局

- 顶部栏：
  - 页面标题“视频播放”
  - 返回按钮
- 播放区：
  - 正常模式下固定高度播放器
  - 全屏模式下沉浸式播放器
- 信息区：
  - 视频标题
  - 视频简介

#### 7.4.3 数据加载流程

1. 页面接收路由参数 `videoId`
2. 通过 `LaunchedEffect(videoId)` 发起详情加载
3. `VideoPlayerViewModel` 调用 `getVideoDetail(videoId)`
4. 仓库层获取视频播放地址和文件元信息
5. 页面刷新 `videoUrl`、`videoTitle`、`videoDescription`
6. 创建 `ExoPlayer` 并开始播放

#### 7.4.4 播放器设计

- 使用 `ExoPlayer.Builder(context).build()`
- 通过 `MediaItem.fromUri(videoUrl)` 构造媒体资源
- `prepare()` 后自动播放
- 通过 `PlayerView` 承载原生播放器视图
- 打开控制栏和缓冲提示

#### 7.4.5 全屏设计

- 全屏状态通过 `isFullscreen` 控制
- 进入全屏时：
  - 强制横屏
  - 隐藏系统状态栏和导航栏
- 退出全屏时：
  - 恢复竖屏
  - 恢复系统栏显示
- 页面销毁时释放播放器并恢复系统状态

#### 7.4.6 生命周期设计

- `remember` 创建播放器实例
- `DisposableEffect` 中释放 `exoPlayer.release()`
- 页面退出时恢复屏幕方向
- 预留 `onPause / onResume` 扩展点，可后续补充前后台播放策略

#### 7.4.7 异常处理

- 播放地址为空：展示错误文案
- 地址失效：提示重新加载
- 元信息获取失败：允许使用最小信息进入播放
- 播放器初始化异常：停止播放并提示失败

### 7.5 文章模块设计

#### 7.5.1 模块职责

- 提供文章列表浏览
- 提供搜索能力
- 提供文章详情阅读

#### 7.5.2 页面设计

- 文章列表页：
  - 顶部搜索栏
  - 列表内容区
  - 加载中 / 空状态 / 错误态
- 文章详情页：
  - 标题
  - 正文内容
  - 返回按钮

#### 7.5.3 说明

- 当前文章接口为模拟接口定义，后续需要替换为真实内容接口

### 7.6 我的模块设计

#### 7.6.1 模块职责

- 展示用户基本信息
- 展示文章数、视频数、收藏数等统计
- 提供设置、关于、隐私政策、用户协议等入口

#### 7.6.2 页面组成

- 用户信息卡片
- 统计信息卡片
- 设置列表
- 应用信息卡片

## 8. 数据模型设计

### 8.1 视频领域模型

```kotlin
@Parcelize
data class Video(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String?,
    val videoUrl: String,
    val duration: Long,
    val uploadTime: String,
    val fileSize: Long
) : Parcelable
```

字段说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | `String` | 视频唯一标识，当前设计取百度网盘 `fs_id` |
| `title` | `String` | 视频标题 |
| `description` | `String` | 视频描述 |
| `thumbnailUrl` | `String?` | 缩略图地址 |
| `videoUrl` | `String` | 实际播放地址 |
| `duration` | `Long` | 播放时长，单位毫秒 |
| `uploadTime` | `String` | 上传或更新时间 |
| `fileSize` | `Long` | 文件大小 |

### 8.2 视频列表响应模型

```kotlin
data class VideoListResponse(
    val videos: List<Video>,
    val hasMore: Boolean,
    val nextPage: Int?
)
```

### 8.3 百度网盘文件模型

来源于 `BaiduPanApi`：

- `BaiduPanFileListResponse`
- `BaiduPanFileItem`
- `BaiduPanVideoUrlResponse`
- `BaiduPanFileMetaResponse`
- `BaiduPanFileMeta`

### 8.4 Token 存储设计

本地通过 `SharedPreferences` 保存以下字段：

| Key | 说明 |
| --- | --- |
| `access_token` | 百度网盘访问令牌 |
| `expires_in` | Token 过期时间戳 |

设计要求：

- 读取 Token 时必须校验是否过期
- 过期 Token 视为无效
- 支持清理 Token 后重新授权

## 9. 接口设计

### 9.1 百度网盘接口设计

#### 9.1.1 获取文件列表

- 接口：`GET /rest/2.0/xpan/file`
- 方法标识：`method=list`
- 用途：拉取指定目录下文件列表

关键请求参数：

| 参数 | 说明 |
| --- | --- |
| `access_token` | 访问令牌 |
| `dir` | 视频目录路径，默认 `/videos` |
| `start` | 分页起始位置 |
| `limit` | 分页大小 |
| `order` | 排序字段 |
| `desc` | 是否降序 |

#### 9.1.2 获取视频播放地址

- 接口：`GET /rest/2.0/xpan/file`
- 方法标识：`method=streaming`
- 用途：获取视频流播放地址

关键请求参数：

| 参数 | 说明 |
| --- | --- |
| `access_token` | 访问令牌 |
| `path` | 视频文件路径 |
| `type` | 播放清晰度类型 |

#### 9.1.3 获取文件元信息

- 接口：`GET /rest/2.0/xpan/multimedia`
- 方法标识：`method=filemetas`
- 用途：获取文件名称、大小、缩略图、时长等信息

### 9.2 仓库接口设计

```kotlin
interface VideoRepository {
    suspend fun getVideos(page: Int, pageSize: Int): Result<VideoListResponse>
    suspend fun getVideoDetail(videoId: String): Result<Video>
    fun getCachedVideos(): Flow<List<Video>>
    suspend fun cacheVideos(videos: List<Video>)
}
```

### 9.3 仓库实现设计

`VideoRepositoryImpl` 职责如下：

- 从 `BaiduPanTokenManager` 读取 Token
- 调用百度网盘文件列表接口
- 过滤非视频文件
- 将网盘文件转换为领域模型
- 调用视频流接口获取播放地址
- 调用元信息接口补充标题、缩略图、时长、大小等信息
- 在远程失败场景下保留开发用模拟数据兜底能力

### 9.4 重要设计约束

- 视频实际来源是百度网盘目录中的现有文件
- 客户端不负责视频上传
- `videoId` 建议统一使用百度网盘 `fs_id`
- 为保证 `getVideoDetail` 正确获取播放地址，建议在列表阶段缓存 `fs_id -> path` 映射，避免仅通过 `videoId` 拼接路径

## 10. 状态与导航设计

### 10.1 导航路由

| 路由 | 说明 |
| --- | --- |
| `main` | 主页面 |
| `article_detail/{articleId}` | 文章详情页 |
| `video_player/{videoId}` | 视频播放页 |

### 10.2 导航关系

```text
main
├── article_tab
│   └── article_detail/{articleId}
├── video_tab
│   └── video_player/{videoId}
└── profile_tab
```

### 10.3 状态流转原则

- ViewModel 负责接收 Intent
- ViewModel 更新 `StateFlow`
- UI 层订阅状态并渲染
- 一次性导航或提示通过 `Channel + Flow` 下发

## 11. 异常与容错设计

### 11.1 授权异常

- 无 Token：跳转授权页或提示登录百度网盘
- Token 过期：清理旧 Token，提示重新授权
- 授权取消：停留当前页并提示授权未完成

### 11.2 网络异常

- 列表接口失败：展示错误页和重试按钮
- 播放地址获取失败：展示错误提示
- 图片加载失败：展示默认占位图

### 11.3 数据异常

- 视频时长为空：前端按 `00:00` 或隐藏时长处理
- 缩略图为空：显示默认封面
- 标题为空：显示“未命名视频”
- 文章内容为空：显示占位提示

### 11.4 兼容性异常

- 不支持的视频格式：展示不支持提示
- 横竖屏切换异常：强制恢复默认方向
- 播放器崩溃：释放资源并提示重新进入

## 12. 安全设计

- 所有远程调用必须使用 HTTPS
- 百度网盘 Token 不得写入日志
- 本地仅保存必要的授权信息
- 登录前必须展示隐私政策与用户协议
- 后续可升级为加密存储方案，如 EncryptedSharedPreferences

## 13. 性能设计

### 13.1 列表性能

- 视频列表采用分页加载，减少单次接口返回量
- 网格列表使用惰性加载组件 `LazyVerticalGrid`
- 图片使用异步加载和缓存

### 13.2 播放性能

- 播放页只在需要时创建播放器
- 页面销毁后立即释放播放器资源
- 默认选择自适应或较低清晰度以提升首播速度

### 13.3 启动与切换性能

- 底部导航页签切换保留状态
- 避免重复初始化子页面

## 14. 日志与监控设计

建议增加以下日志与埋点：

- 百度网盘授权开始、成功、失败
- 视频列表请求开始、成功、失败
- 视频点击
- 视频首帧播放成功
- 视频播放失败
- 文章列表加载成功、失败

日志输出要求：

- 只记录必要上下文
- 不打印敏感 Token 和完整授权 URL

## 15. 测试设计

### 15.1 单元测试

- `VideoRepositoryImpl` 文件过滤逻辑
- 视频扩展名识别逻辑
- Token 过期判断逻辑
- ViewModel 状态切换逻辑

### 15.2 UI 测试

- 首页底部导航切换
- 视频列表加载展示
- 点击视频进入播放页
- 播放页全屏切换
- 文章搜索与详情跳转

### 15.3 联调测试

- 百度网盘授权完整链路
- 文件列表拉取
- 视频流地址获取
- 元信息获取
- Token 失效后的重新授权

### 15.4 验收测试重点

- 未授权时的视频页行为是否符合预期
- 视频列表分页是否存在重复加载
- 播放页横竖屏切换是否稳定
- 弱网情况下提示是否明确

## 16. 部署与配置设计

### 16.1 客户端配置项

| 配置项 | 说明 |
| --- | --- |
| 百度网盘 `CLIENT_ID` | 开放平台应用标识 |
| `REDIRECT_URI` | 授权回调地址 |
| `SCOPE` | 网盘授权范围 |
| `VIDEO_FOLDER_PATH` | 百度网盘视频目录 |

### 16.2 环境说明

- 开发环境：可使用模拟数据兜底
- 测试环境：接入真实百度网盘授权与目录
- 生产环境：使用正式 AppKey、回调地址和视频目录

## 17. 已知限制与后续优化

### 17.1 已知限制

- 当前授权回调与换 Token 流程尚需补齐联调实现
- 当前仓库层对视频路径的管理仍需增强
- 当前视频缓存能力尚未实现
- 当前文章接口仍为模拟定义

### 17.2 优化建议

- 增加 `fs_id -> path` 本地映射缓存
- 增加视频播放历史
- 增加收藏能力
- 增加最近播放和继续播放
- 增加更完善的播放器错误码处理
- 将 Token 存储升级为加密存储

## 18. 结论

本详细设计方案基于当前工程现状，已经覆盖视频播放 APP 的主要模块、数据流、接口调用、页面设计和异常处理策略，可直接作为客户端开发和联调的实施依据。

其中，视频功能的核心链路为：

1. 百度网盘授权
2. 拉取指定目录中的现有视频列表
3. 点击视频进入播放页
4. 获取播放地址与元信息
5. 使用 Media3 ExoPlayer 完成播放

后续只需继续补齐授权回调、真实接口联调和少量数据映射增强，即可逐步收敛到可上线版本。
