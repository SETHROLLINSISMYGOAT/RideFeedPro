package com.example.ridefeedpro.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import com.example.ridefeedpro.data.model.Post
import com.example.ridefeedpro.data.repository.PostRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest

/** Empty search means “show the normal feed”, not an empty list of posts. */
sealed interface FeedSearchUiState {
    data object ShowMainFeed : FeedSearchUiState
    data class SearchResults(val posts: List<Post>) : FeedSearchUiState
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val repo: PostRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    fun setQuery(query: String) {
        searchQuery.value = query
    }

    val searchUiState = searchQuery
        .debounce(500)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            callbackFlow {
                if (query.isBlank()) {
                    trySend(FeedSearchUiState.ShowMainFeed)
                    close()
                    return@callbackFlow
                }

                repo.searchPosts(query) { posts, _ ->
                    trySend(FeedSearchUiState.SearchResults(posts ?: emptyList()))
                    close()
                }

                awaitClose { }
            }
        }
}
