package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ArticleEntity::class,
        McqEntity::class,
        OneLinerEntity::class,
        MockTestEntity::class,
        MockTestResultEntity::class,
        MonthlyMagazineEntity::class,
        BiharSpecialNoteEntity::class,
        UserNoteEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun mcqDao(): McqDao
    abstract fun oneLinerDao(): OneLinerDao
    abstract fun mockTestDao(): MockTestDao
    abstract fun monthlyMagazineDao(): MonthlyMagazineDao
    abstract fun biharSpecialDao(): BiharSpecialDao
    abstract fun userNoteDao(): UserNoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sf_current_affairs.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
