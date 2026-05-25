package com.example.ridefeedpro.data.repository

import android.net.Uri
import com.example.ridefeedpro.data.local.dao.PostDao
import com.example.ridefeedpro.data.mapper.toEntity
import com.example.ridefeedpro.data.mapper.toPost
import com.example.ridefeedpro.data.model.Post
import com.example.ridefeedpro.data.remote.PostFirestoreSource
import com.example.ridefeedpro.data.remote.StorageSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PostRepository(
    private val source: PostFirestoreSource,
    private val storage: StorageSource,
    private val dao: PostDao
) {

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
    fun getMorePosts(cb: (List<Post>, String?) -> Unit) {
        source.getMorePosts(cb)
    }
    fun searchPosts(query: String, cb: (List<Post>?, String?) -> Unit) {

        source.searchPosts(query, cb)
    }
    fun getPostsSynced(cb: (List<Post>) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val cached = dao.getPosts()

            withContext(Dispatchers.Main) {
                cb(cached.map { it.toPost() })
            }

            source.getPosts { posts, _ ->
                val newEntities = posts.map { it.toEntity() }
                val cachedIds = cached.map { it.id }.toSet()
                val newIds = newEntities.map { it.id }.toSet()

                if (cachedIds != newIds) {
                    CoroutineScope(Dispatchers.IO).launch {
                        dao.clearPosts()
                        dao.insertPosts(newEntities)

                        withContext(Dispatchers.Main) {
                            cb(posts)
                        }
                    }
                }
            }
        }
    }
    fun getPostsOfflineFirst(cb: (List<Post>) -> Unit) {

        CoroutineScope(Dispatchers.IO).launch {

            // 1️⃣ LOAD FROM ROOM (FAST)
            val cached = dao.getPosts()

            withContext(Dispatchers.Main) {
                cb(cached.map { it.toPost() })
            }

            // 2️⃣ FETCH FROM FIRESTORE
            source.getPosts { posts, _ ->

                if (posts != null) {

                    CoroutineScope(Dispatchers.IO).launch {

                        // 3️⃣ SAVE TO ROOM
                        dao.clearPosts()
                        dao.insertPosts(posts.map { it.toEntity() })

                        withContext(Dispatchers.Main) {
                            cb(posts) // UI refresh
                        }
                    }
                }
            }
        }
    }
    fun listenPosts(cb: (List<Post>) -> Unit) {
        source.listenPosts(cb)
    }

}