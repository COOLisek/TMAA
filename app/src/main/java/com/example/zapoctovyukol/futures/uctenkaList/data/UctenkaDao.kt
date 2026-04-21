package com.example.zapoctovyukol.futures.uctenkaList.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UctenkaDao {
    @Query("SELECT * FROM uctenky")
    fun getAllItems(): Flow<List<UctenkyItem>>

    // vrací id kategorií které jsou přiřazené nějáké účtence
    @Query("SELECT category FROM uctenky")
    fun getAllItemsCategoryId(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: UctenkyItem)

    @Delete
    suspend fun deleteItem(item: UctenkyItem)

    @Update
    suspend fun updateItem(item: UctenkyItem)
}

