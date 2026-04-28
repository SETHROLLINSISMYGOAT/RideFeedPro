package com.example.ridefeedpro.data.repository

import android.net.Uri
import com.example.ridefeedpro.data.model.Post
import com.example.ridefeedpro.data.remote.FirebaseAuthSource
import com.example.ridefeedpro.data.remote.FirestoreSource
import com.example.ridefeedpro.data.remote.PostFirestoreSource
import com.example.ridefeedpro.data.remote.StorageSource

class PostRepository(private val source: PostFirestoreSource,private val storage: StorageSource) {
    fun createPost(post: Post, cb: (Boolean, String?) -> Unit) {
        source.createPost(post, cb)
    }
    fun createPostWithImage(uri: Uri, caption: String, userId:String, cb: (Boolean, String?) -> Unit) {

        storage.uploadImage(uri , userId) { url, error ->
             if(url==null){
                 cb(false,error)
                 return@uploadImage
             }
            val post = Post(
                id = System.currentTimeMillis().toString(),
                userId = userId,
                imageUrl = url,
                caption = caption
            )
            source.createPost(post,cb)

        }
    }
    fun getPosts(cb: (List<Post>?, String?) -> Unit) {
        source.getPosts(cb)
    }

}