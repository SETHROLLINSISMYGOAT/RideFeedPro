package com.example.ridefeedpro

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ridefeedpro.data.remote.FirestoreSource
import com.example.ridefeedpro.data.remote.PostFirestoreSource
import com.example.ridefeedpro.data.remote.StorageSource
import com.example.ridefeedpro.data.repository.PostRepository
import com.example.ridefeedpro.data.repository.UserRepository
import com.example.ridefeedpro.ui.feed.PostAdapter
import com.example.ridefeedpro.ui.post.CreatePostActivity
import com.example.ridefeedpro.viewmodel.PostViewModel
import com.example.ridefeedpro.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private val userViewModel = UserViewModel(
        UserRepository(FirestoreSource())
    )

    private val postViewModel = PostViewModel(
        PostRepository(
            PostFirestoreSource(),
            StorageSource()
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val firebaseUser = FirebaseAuth.getInstance().currentUser

        if (firebaseUser == null) {
            Log.d("USER", "No user logged in")
            return
        }

        val uid = firebaseUser.uid

        // 🔹 Fetch user
        userViewModel.getUser(uid) { user, error ->
            if (user != null) {
                Log.d("USER", user.name)
            } else {
                Log.d("USER", error ?: "User not found")
            }
        }

        // 🔹 RecyclerView setup
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val adapter = PostAdapter(mutableListOf())
        recyclerView.adapter = adapter

        // 🔹 Load posts
        postViewModel.getPosts { posts, error ->

            if (error != null) {
                Log.d("FEED", error)
                return@getPosts
            }

            if (posts != null) {
                adapter.updatePosts(posts)
            } else {
                Log.d("FEED", "No posts found")
            }
        }

        // 🔹 Navigate to Create Post
        findViewById<Button>(R.id.createPostBtn).setOnClickListener {
            startActivity(Intent(this, CreatePostActivity::class.java))
        }
    }
}