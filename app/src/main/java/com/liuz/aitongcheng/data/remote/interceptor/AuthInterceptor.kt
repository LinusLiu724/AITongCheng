package com.liuz.aitongcheng.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Response

/**
 * 认证拦截器
 * 用于添加通用的请求头，如认证信息、设备信息等
 */
class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()

        // 添加通用请求头
        requestBuilder.apply {
            header("Accept", "application/json")
            header("Content-Type", "application/json")
            header("User-Agent", "AiTongCheng-Android/1.0")
        }

        // 如果需要添加认证token，可以在这里添加
        // val token = getToken()
        // token?.let { header("Authorization", "Bearer $it") }

        val request = requestBuilder.build()
        return chain.proceed(request)
    }
}
