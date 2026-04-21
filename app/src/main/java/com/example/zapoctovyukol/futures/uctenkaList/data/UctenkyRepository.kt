package com.example.zapoctovyukol.futures.uctenkaList.data

import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class UctenkyRepository(private val uctenkaDao: UctenkaDao) {




    val allItems: Flow<List<UctenkyItem>> = uctenkaDao.getAllItems()

    suspend fun insertUctenka(uctenka: UctenkyItem) {
        uctenkaDao.insertItem(uctenka)
    }


    val allItemsCategoryIds: Flow<List<Int>> = uctenkaDao.getAllItemsCategoryId()

    suspend fun deleteUctenka(uctenka: UctenkyItem) {
        uctenkaDao.deleteItem(uctenka)
    }


    private val storage = FirebaseStorage.getInstance().reference

    suspend fun uploadImage(uri: Uri): String? {
        return try {
            val fileName = UUID.randomUUID().toString() + ".jpg"
            val ref = storage.child("receipts/$fileName")
            ref.putFile(uri).await()
            ref.downloadUrl.await().toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private val db = Firebase.firestore("zapocet")
    private val uctenkyCollection = db.collection("uctenky")

    suspend fun saveToFirestore(item: UctenkyItem) {
        uctenkyCollection.add(item).await()
    }

}