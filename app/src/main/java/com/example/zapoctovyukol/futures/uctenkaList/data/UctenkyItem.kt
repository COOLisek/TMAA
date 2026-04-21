package com.example.zapoctovyukol.futures.uctenkaList.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "uctenky")
data class UctenkyItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: Int,
    val date: Long = System.currentTimeMillis(),
    val img: String = "https://www.upol.cz/fileadmin/_processed_/f/2/csm_rektorat-duda_21445c892a.jpg"
)
