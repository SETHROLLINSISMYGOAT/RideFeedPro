package com.example.ridefeedpro.data.local.dao
import androidx.room.*
import com.example.ridefeedpro.data.local.entity.PostEntity

@Dao
interface PostDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    suspend fun getPosts(): List<PostEntity>

    @Query("DELETE FROM posts")
    suspend fun clearPosts()
}