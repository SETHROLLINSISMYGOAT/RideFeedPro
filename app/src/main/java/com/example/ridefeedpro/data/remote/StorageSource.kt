package com.example.ridefeedpro.data.remote

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage

class StorageSource{
    private val storage = FirebaseStorage.getInstance()

     fun uploadImage(uri: Uri, userId : String,cb: (String?, String?) -> Unit) {
        val ref = storage.reference.child("images/$userId/${System.currentTimeMillis()}.jpg")

        ref.putFile(uri)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { uri ->
                    cb(uri.toString(), null)
                }
            }
            .addOnFailureListener {
                cb(null, it.message)
            }
    }
}