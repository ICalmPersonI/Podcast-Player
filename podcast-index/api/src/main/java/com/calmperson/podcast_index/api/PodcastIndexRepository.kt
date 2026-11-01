package com.calmperson.podcast_index.api

import com.calmperson.podcast_index.api.model.Categories
import com.calmperson.podcast_index.api.model.Episodes
import com.calmperson.podcast_index.api.model.FeedList
import kotlinx.coroutines.flow.Flow

interface PodcastIndexRepository {
    fun search(query: String): Flow<NetworkResult<FeedList>>
    fun getEpisodesByFeedId(id: Long): Flow<NetworkResult<Episodes>>
    fun getCategories(): Flow<NetworkResult<Categories>>
    fun trending(categoryId: Int): Flow<NetworkResult<FeedList>>
}