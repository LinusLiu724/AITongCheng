package com.liuz.aitongcheng

import android.app.Application

/**
 * 应用入口
 */
class AiTongChengApplication : Application() {
    
    companion object {
        lateinit var instance: AiTongChengApplication
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
