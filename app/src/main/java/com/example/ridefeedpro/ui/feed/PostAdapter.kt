package com.example.ridefeedpro.ui.feed

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.model.Post

class PostAdapter(private val list: MutableList<Post>) :
    RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.postImage)
        val caption: TextView = view.findViewById(R.id.postCaption)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    fun updatePosts(newPosts: List<Post>) {
        list.clear()
        list.addAll(newPosts)
        notifyDataSetChanged()
    }

    fun addPosts(newPosts: List<Post>) {
        val start = list.size
        list.addAll(newPosts)
        notifyItemRangeInserted(start, newPosts.size)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = list[position]
        holder.caption.text = post.caption

        if (post.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(post.imageUrl)
                .placeholder(android.R.color.darker_gray)
                .into(holder.image)
        } else {
            holder.image.setImageResource(android.R.color.darker_gray)
        }
    }

    override fun getItemCount(): Int = list.size
}