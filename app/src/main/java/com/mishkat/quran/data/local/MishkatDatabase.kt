package com.mishkat.quran.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mishkat.quran.data.local.dao.AyahDao
import com.mishkat.quran.data.local.dao.BookmarkDao
import com.mishkat.quran.data.local.dao.HifzReviewDao
import com.mishkat.quran.data.local.dao.SurahDao
import com.mishkat.quran.data.local.dao.TadabburDao
import com.mishkat.quran.data.local.dao.TafsirDao
import com.mishkat.quran.data.local.entity.AyahEntity
import com.mishkat.quran.data.local.entity.BookmarkEntity
import com.mishkat.quran.data.local.entity.HifzReviewEntity
import com.mishkat.quran.data.local.entity.SurahEntity
import com.mishkat.quran.data.local.entity.TadabburNoteEntity
import com.mishkat.quran.data.local.entity.TafsirEntity

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        TafsirEntity::class,
        BookmarkEntity::class,
        TadabburNoteEntity::class,
        HifzReviewEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MishkatDatabase : RoomDatabase() {
    abstract fun surahDao(): SurahDao
    abstract fun ayahDao(): AyahDao
    abstract fun tafsirDao(): TafsirDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun tadabburDao(): TadabburDao
    abstract fun hifzReviewDao(): HifzReviewDao

    companion object {
        @Volatile
        private var instance: MishkatDatabase? = null

        fun getInstance(context: Context): MishkatDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun assetExists(context: Context, assetPath: String): Boolean {
            return try {
                context.assets.open(assetPath).use { true }
            } catch (_: Exception) {
                false
            }
        }

        private fun buildDatabase(context: Context): MishkatDatabase {
            val builder = Room.databaseBuilder(
                context,
                MishkatDatabase::class.java,
                LocalDatabaseContract.DATABASE_NAME
            )
            if (assetExists(context, LocalDatabaseContract.DATABASE_ASSET_PATH)) {
                builder.createFromAsset(LocalDatabaseContract.DATABASE_ASSET_PATH)
            }
            return builder
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}
