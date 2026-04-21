package com.example.zapoctovyukol.futures.categorylist.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "category_item")
data class CategoryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
)
