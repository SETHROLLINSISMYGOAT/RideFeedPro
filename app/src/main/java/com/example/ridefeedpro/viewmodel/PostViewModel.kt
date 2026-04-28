package com.example.ridefeedpro.viewmodel



import androidx.lifecycle.ViewModel
import com.example.ridefeedpro.data.model.Post
import com.example.ridefeedpro.data.repository.PostRepository

class PostViewModel(private val repo: PostRepository) : ViewModel() {

    fun createPost(post: Post, cb: (Boolean, String?) -> Unit) {
        repo.createPost(post, cb)
    }
    fun getPosts(cb: (List<Post>?, String?) -> Unit) {
        repo.getPosts(cb)
    }
}