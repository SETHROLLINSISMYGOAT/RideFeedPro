package com.example.ridefeedpro

import androidx.recyclerview.widget.DiffUtil
import com.example.ridefeedpro.data.model.Post

class PostDiff(private val old:List<Post>, private val new:List<Post>): DiffUtil.Callback() {
    override fun getOldListSize() = old.size
    override fun  getNewListSize() = new.size
    override fun areItemsTheSame(oldPos:Int, newPos:Int): Boolean{
        return old[oldPos].id == new[newPos].id

    }
    override fun areContentsTheSame(oldPos:Int, newPos:Int): Boolean{
        return old[oldPos] == new[newPos]

    }
}