package org.shiamyanmar.companion.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import org.shiamyanmar.companion.data.local.dao.BookmarkDao
import org.shiamyanmar.companion.data.local.dao.ReadingProgressDao
import org.shiamyanmar.companion.data.local.entity.BookmarkEntity
import org.shiamyanmar.companion.data.local.entity.ReadingProgressEntity

@Database(
    entities = [
        BookmarkEntity::class,
        ReadingProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ShiaMyanmarDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun readingProgressDao(): ReadingProgressDao

    companion object {
        @Volatile
        private var instance: ShiaMyanmarDatabase? = null

        fun getInstance(context: Context): ShiaMyanmarDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShiaMyanmarDatabase::class.java,
                    "shia_myanmar_db"
                ).build().also { instance = it }
            }
        }
    }
}
