package com.liuz.aitongcheng.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * 百度网盘 Token 管理器
 * 用于存储和管理 access_token
 */
class BaiduPanTokenManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    /**
     * 保存 Access Token
     */
    fun saveAccessToken(token: String, expiresIn: Long) {
        prefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, token)
            putLong(KEY_EXPIRES_IN, System.currentTimeMillis() + expiresIn * 1000)
            apply()
        }
    }

    /**
     * 获取 Access Token
     */
    fun getAccessToken(): String? {
        val token = prefs.getString(KEY_ACCESS_TOKEN, null)
        val expiresIn = prefs.getLong(KEY_EXPIRES_IN, 0)

        // 检查 token 是否过期
        return if (token != null && System.currentTimeMillis() < expiresIn) {
            token
        } else {
            null
        }
    }

    /**
     * 清除 Token
     */
    fun clearToken() {
        prefs.edit().apply {
            remove(KEY_ACCESS_TOKEN)
            remove(KEY_EXPIRES_IN)
            apply()
        }
    }

    /**
     * 检查是否已登录
     */
    fun isLoggedIn(): Boolean {
        return getAccessToken() != null
    }

    companion object {
        private const val PREFS_NAME = "baidu_pan_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_EXPIRES_IN = "expires_in"
    }
}
