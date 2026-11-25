package com.calmperson.podcast_index.api

import com.calmperson.podcast_index.api.model.CategoryRemote
import com.calmperson.podcast_index.api.model.EpisodeRemote
import com.calmperson.podcast_index.api.model.FeedRemote
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration

interface PodcastIndexRepository {
    fun searchFeeds(query: String, max: Int = 20): Flow<NetworkResult<List<FeedRemote>>>
    fun searchEpisodes(query: String, max: Int = 20): Flow<NetworkResult<List<EpisodeRemote>>>
    fun getEpisodesByFeedId(id: Long, max: Int, since: Duration?): Flow<NetworkResult<List<EpisodeRemote>>>
    fun getFeedByFeedId(id: Long): Flow<NetworkResult<FeedRemote>>
    fun getEpisodeByEpisodeId(id: Long): Flow<NetworkResult<EpisodeRemote>>
    fun getCategories(): Flow<NetworkResult<List<CategoryRemote>>>
    fun getTrendingByCategoryId(categoryId: Int, max: Int = 20): Flow<NetworkResult<List<FeedRemote>>>
}