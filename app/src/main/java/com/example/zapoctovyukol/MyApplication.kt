package com.example.zapoctovyukol

import android.app.Application
import com.example.zapoctovyukol.core.database.AppDatabase
import com.example.zapoctovyukol.futures.categorylist.data.CategoryRepository

class MyApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { CategoryRepository(database.categoryDao()) }
}