package com.example.ridefeedpro.data.mapper

import com.example.ridefeedpro.data.local.entity.PostEntity
import com.example.ridefeedpro.data.model.Post

fun Post.toEntity(): PostEntity {
    return PostEntity(
        id = id,
        userId = userId,
        imageUrl = imageUrl,
        caption = caption,
        timestamp = timestamp
    )
}

fun PostEntity.toPost(): Post {
    return Post(
        id = id,
        userId = userId,
        imageUrl = imageUrl,
        caption = caption,
        timestamp = timestamp
    )
}