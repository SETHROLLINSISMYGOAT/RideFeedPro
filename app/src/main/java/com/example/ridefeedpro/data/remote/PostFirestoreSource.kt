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

    fun getMorePosts(cb: (List<Post>, String?) -> Unit) {
        val query = db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(10)

        val finalQuery = if (lastDocument != null) query.startAfter(lastDocument!!) else query

        finalQuery.get()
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
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, _ ->
                val posts = mutableListOf<Post>()
                value?.documents?.forEach {
                    val post = it.toObject(Post::class.java)
                    if (post != null) posts.add(post)
                }
                cb(posts)
            }
    }

    fun listenPostsExcludeUser(currentUserId: String, cb: (List<Post>) -> Unit) {
        db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, _ ->
                val posts = mutableListOf<Post>()
                value?.documents?.forEach {
                    val post = it.toObject(Post::class.java)
                    if (post != null && post.userId != currentUserId) {
                        posts.add(post)
                    }
                }
                cb(posts)
            }
    }

    fun searchPosts(queryText: String, cb: (List<Post>?, String?) -> Unit) {
        db.collection("posts")
            .orderBy("caption")
            .startAt(queryText)
            .endAt(queryText + "\uf8ff")
            .get()
            .addOnSuccessListener { result ->
                val posts = result.toObjects(Post::class.java)
                cb(posts, null)
            }
            .addOnFailureListener {
                cb(null, it.message)
            }
    }
}