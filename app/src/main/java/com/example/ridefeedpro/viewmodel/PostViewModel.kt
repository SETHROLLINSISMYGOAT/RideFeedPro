package com.example.ridefeedpro.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ridefeedpro.data.model.Post
import com.example.ridefeedpro.data.repository.PostRepository

class PostViewModel(val repo: PostRepository) : ViewModel() {

    fun createPost(post: Post, cb: (Boolean, String?) -> Unit) {
        repo.createPost(post, cb)
    }
    fun getPosts(cb: (List<Post>?, String?) -> Unit) {
        repo.getPosts(cb)
    }
    fun getMorePosts(cb: (List<Post>, String?) -> Unit) {
        repo.getMorePosts(cb)
    }
    fun getPostsOfflineFirst(cb: (List<Post>) -> Unit) {
        repo.getPostsOfflineFirst(cb)
    }
    fun listenPosts(cb: (List<Post>) -> Unit) {
        repo.listenPosts(cb)
    }
    fun listenPostsExcludeUser(currentUserId: String, cb: (List<Post>) -> Unit) {
        repo.listenPostsExcludeUser(currentUserId, cb)
    }
    fun getPostsSynced(cb: (List<Post>) -> Unit) {
        repo.getPostsSynced(cb)
    }
}