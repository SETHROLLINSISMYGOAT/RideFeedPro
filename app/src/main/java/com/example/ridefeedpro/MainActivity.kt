package com.example.ridefeedpro

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ridefeedpro.data.local.AppDatabase
import com.example.ridefeedpro.data.model.Post
import com.example.ridefeedpro.data.remote.FirestoreSource
import com.example.ridefeedpro.data.remote.PostFirestoreSource
import com.example.ridefeedpro.data.remote.StorageSource
import com.example.ridefeedpro.data.repository.PostRepository
import com.example.ridefeedpro.data.repository.UserRepository
import com.example.ridefeedpro.ui.feed.PostAdapter
import com.example.ridefeedpro.ui.post.CreatePostActivity
import com.example.ridefeedpro.viewmodel.FeedSearchUiState
import com.example.ridefeedpro.viewmodel.PostViewModel
import com.example.ridefeedpro.viewmodel.SearchViewModel
import com.example.ridefeedpro.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private var isLoading = false

    lateinit var searchViewModel: SearchViewModel
    private val userViewModel = UserViewModel(
        UserRepository(FirestoreSource())
    )
    private lateinit var adapter: PostAdapter
    lateinit var postViewModel: PostViewModel

    /** Latest list from Room/network sync; used when search is cleared. */
    private val mainFeedPosts = mutableListOf<Post>()

    /** Mirrors search field so sync callbacks know whether to refresh the list UI. */
    private var searchQueryText = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val db = AppDatabase.getDatabase(this)
        postViewModel = PostViewModel(
            PostRepository(
                PostFirestoreSource(),
                StorageSource(),
                db.postDao()
            )
        )
        searchViewModel = SearchViewModel(postViewModel.repo)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = PostAdapter(mutableListOf())
        recyclerView.adapter = adapter

        val searchInput = findViewById<EditText>(R.id.searchInput)
        searchInput.addTextChangedListener { editable ->
            searchQueryText = editable?.toString().orEmpty()
            searchViewModel.setQuery(searchQueryText)
        }

        lifecycleScope.launch {
            searchViewModel.searchUiState.collect { state ->
                when (state) {
                    FeedSearchUiState.ShowMainFeed -> adapter.updatePosts(mainFeedPosts.toList())
                    is FeedSearchUiState.SearchResults -> adapter.updatePosts(state.posts)
                }
            }
        }

        findViewById<Button>(R.id.createPostBtn).setOnClickListener {
            startActivity(Intent(this, CreatePostActivity::class.java))
        }

        val firebaseUser = FirebaseAuth.getInstance().currentUser
        if (firebaseUser == null) {
            Log.d("USER", "No user logged in")
            return
        }

        val uid = firebaseUser.uid

        userViewModel.getUser(uid) { user, error ->
            if (user != null) {
                Log.d("USER", user.name)
            } else {
                Log.d("USER", error ?: "User not found")
            }
        }

        postViewModel.getPostsSynced { posts ->
            mainFeedPosts.clear()
            mainFeedPosts.addAll(posts)
            if (searchQueryText.isBlank()) {
                adapter.updatePosts(posts)
            }
        }

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)

                val layoutManager = rv.layoutManager as LinearLayoutManager
                val total = layoutManager.itemCount
                val lastVisible = layoutManager.findLastVisibleItemPosition()

                if (!isLoading && lastVisible >= total - 3) {
                    isLoading = true

                    postViewModel.getMorePosts { newPosts, _ ->
                        adapter.addPosts(newPosts)
                        mainFeedPosts.addAll(newPosts)
                        isLoading = false
                    }
                }
            }
        })
    }
}
