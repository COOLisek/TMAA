package com.example.zapoctovyukol.futures.uctenkaList.data

import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class UctenkyRepository(private val uctenkaDao: UctenkaDao) {


    val allItems: Flow<List<UctenkyItem>> = uctenkaDao.getAllItems()

    suspend fun insertUctenka(uctenka: UctenkyItem) {
        uctenkaDao.insertItem(uctenka)
    }


    val allItemsCategoryIds: Flow<List<Int>> = uctenkaDao.getAllItemsCategoryId()

    suspend fun deleteUctenka(uctenka: UctenkyItem) {
        uctenkaDao.deleteItem(uctenka)
    }


    ///
    // Nahrání do firbase storage
    //
    private val storage = FirebaseStorage.getInstance().reference

    suspend fun uploadImage(uri: Uri, name: String): String? {
        val timestamp = System.currentTimeMillis()
        val ref = storage.child("receipts/${name}_$timestamp.jpg")
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }


    //
    // Nahrání do Firestore
    //
    private val db = Firebase.firestore("zapocet")
    private val uctenkyCollection = db.collection("uctenky")

    suspend fun saveToFirestore(item: UctenkyItem) {
        uctenkyCollection.add(item).await()
    }

}