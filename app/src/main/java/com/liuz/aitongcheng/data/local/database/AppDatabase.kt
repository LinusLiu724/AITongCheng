package com.liuz.aitongcheng.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.liuz.aitongcheng.data.local.dao.ArticleDao
import com.liuz.aitongcheng.data.local.dao.VideoDao
import com.liuz.aitongcheng.data.local.entity.ArticleEntity
import com.liuz.aitongcheng.data.local.entity.VideoEntity

/**
 * 应用数据库
 */
@Database(
    entities = [ArticleEntity::class, VideoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun videoDao(): VideoDao

    companion object {
        const val DATABASE_NAME = "aitongcheng.db"
    }
}
