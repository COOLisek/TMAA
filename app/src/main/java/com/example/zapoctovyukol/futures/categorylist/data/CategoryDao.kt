package com.example.zapoctovyukol.futures.categorylist.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM category_item")
    fun getAllItems(): Flow<List<CategoryItem>>

    @Query("SELECT name FROM category_item WHERE id = :id")
    fun getCategoryNameById(id: Int): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: CategoryItem)

    @Delete
    suspend fun deleteItem(item: CategoryItem)

    @Update
    suspend fun updateItem(item: CategoryItem)
}