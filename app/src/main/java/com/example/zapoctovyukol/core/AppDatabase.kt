package com.example.zapoctovyukol.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.zapoctovyukol.futures.categorylist.data.CategoryDao
import com.example.zapoctovyukol.futures.categorylist.data.CategoryItem
import com.example.zapoctovyukol.futures.uctenkaList.data.UctenkaDao
import com.example.zapoctovyukol.futures.uctenkaList.data.UctenkyItem

@Database(entities = [CategoryItem::class, UctenkyItem::class], version = 3)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun uctenkaDao(): UctenkaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "databaze_zapocet"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
