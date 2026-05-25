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

    fun createPostWithImage(uri: Uri, caption: String, userId: String, cb: (Boolean, String?) -> Unit) {
        storage.uploadImage(uri, userId) { url, error ->
            if (url == null) {
                cb(false, error ?: "Image upload failed")
                return@uploadImage
            }
            val post = Post(
                id = java.util.UUID.randomUUID().toString(),
                userId = userId,
                imageUrl = url,
                caption = caption,
                timestamp = System.currentTimeMillis()
            )
            source.createPost(post, cb)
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
        source.getPosts { posts, _ ->
            if (posts != null) {
                val newEntities = posts.map { it.toEntity() }
                CoroutineScope(Dispatchers.IO).launch {
                    val cached = dao.getPosts()
                    val cachedIds = cached.map { it.id }
                    val newIds = newEntities.map { it.id }

                    if (cachedIds != newIds) {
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
            // 1. LOAD FROM ROOM (FAST)
            val cached = dao.getPosts()
            withContext(Dispatchers.Main) {
                cb(cached.map { it.toPost() })
            }

            // 2. FETCH FROM FIRESTORE
            source.getPosts { posts, _ ->
                if (posts != null) {
                    CoroutineScope(Dispatchers.IO).launch {
                        // 3. SAVE TO ROOM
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

    fun listenPostsExcludeUser(currentUserId: String, cb: (List<Post>) -> Unit) {
        source.listenPostsExcludeUser(currentUserId, cb)
    }
}