package com.example.ridefeedpro.data.remote

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage

class StorageSource {
    private val storage = FirebaseStorage.getInstance()

    fun uploadImage(uri: Uri, userId: String, cb: (String?, String?) -> Unit) {
        val timestamp = System.currentTimeMillis()
        val fileName = "post_${userId}_${timestamp}.jpg"
        val ref = storage.reference.child("posts/$fileName")

        ref.putFile(uri)
            .addOnSuccessListener {
                ref.downloadUrl
                    .addOnSuccessListener { downloadUrl ->
                        cb(downloadUrl.toString(), null)
                    }
                    .addOnFailureListener { exception ->
                        cb(null, "Failed to get image URL: ${exception.message}")
                    }
            }
            .addOnFailureListener { exception ->
                cb(null, "Image upload failed: ${exception.message ?: "Unknown error"}")
            }
    }
}