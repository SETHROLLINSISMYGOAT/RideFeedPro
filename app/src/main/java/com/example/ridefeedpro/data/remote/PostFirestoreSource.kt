package com.example.ridefeedpro.data.remote

import com.example.ridefeedpro.data.model.Post
import com.google.firebase.firestore.FirebaseFirestore

class PostFirestoreSource {

    private val db = FirebaseFirestore.getInstance()

    fun createPost(post: Post, cb: (Boolean, String?) -> Unit) {

        val docRef = db.collection("posts").document()

        val newPost = post.copy(id = docRef.id)

        docRef.set(newPost)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) cb(true, null)
                else cb(false, task.exception?.message)
            }
    }
    fun getPosts(cb: (List<Post>?, String?) -> Unit) {
        db.collection("posts").orderBy("timestamp").get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val list = task.result?.map { it.toObject(Post::class.java) }
                    cb(list, null)
                } else cb(null, task.exception?.message)
            }
    }
}