package com.example.ridefeedpro.data.remote

import com.example.ridefeedpro.data.model.Post
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class PostFirestoreSource {

    private val db = FirebaseFirestore.getInstance()
    private var lastDocument: DocumentSnapshot? = null

    fun createPost(post: Post, cb: (Boolean, String?) -> Unit) {

        val docRef = db.collection("posts").document()

        val newPost = post.copy(id = docRef.id)

        docRef.set(newPost)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) cb(true, null)
                else cb(false, task.exception?.message)
            }
    }
    fun getPosts(cb: (List<Post>, String?) -> Unit) {

        db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { result ->

                val posts = result.toObjects(Post::class.java)

                if (result.documents.isNotEmpty()) {
                    lastDocument = result.documents.last()
                }

                cb(posts, null)
            }
            .addOnFailureListener {
                cb(emptyList(), it.message)
            }
    }
    fun searchPosts(query: String, cb: (List<Post>?, String?) -> Unit) {

        db.collection("posts")
            .orderBy("caption")
            .startAt(query)
            .endAt(query + "\uf8ff")
            .get()
            .addOnSuccessListener {
                cb(it.toObjects(Post::class.java), null)
            }
            .addOnFailureListener {
                cb(null, it.message)
            }
    }
    fun getMorePosts(cb: (List<Post>, String?) -> Unit) {

        val last = lastDocument ?: return

        db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .startAfter(last)
            .limit(10)
            .get()
            .addOnSuccessListener { result ->

                val posts = result.toObjects(Post::class.java)

                if (result.documents.isNotEmpty()) {
                    lastDocument = result.documents.last()
                }

                cb(posts, null)
            }
            .addOnFailureListener {
                cb(emptyList(), it.message)
            }

    }
    fun listenPosts(cb: (List<Post>) -> Unit) {

        db.collection("posts")
            .addSnapshotListener { value, _ ->

                val posts = mutableListOf<Post>()

                value?.documents?.forEach {

                    val post = it.toObject(Post::class.java)

                    if (post != null)
                        posts.add(post)
                }

                cb(posts)
            }
    }
}