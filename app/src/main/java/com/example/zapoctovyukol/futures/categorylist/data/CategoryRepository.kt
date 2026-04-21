package com.example.zapoctovyukol.futures.categorylist.data

import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val categoryDao: CategoryDao) {
    val allItems: Flow<List<CategoryItem>> = categoryDao.getAllItems()

    fun getCategoryNameById(id: Int): Flow<String?> {
        return categoryDao.getCategoryNameById(id)
    }

    suspend fun addItem(item: CategoryItem) {
        categoryDao.insertItem(item)
    }

    suspend fun deleteItem(item: CategoryItem) {
        categoryDao.deleteItem(item)
    }

    suspend fun updateItem(item: CategoryItem) {
        categoryDao.updateItem(item)
    }
}