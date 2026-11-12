package com.calmperson.podcast_index.api

import com.calmperson.podcast_index.api.model.Categories
import com.calmperson.podcast_index.api.model.Episode
import com.calmperson.podcast_index.api.model.EpisodeList
import com.calmperson.podcast_index.api.model.Feed
import com.calmperson.podcast_index.api.model.FeedList
import kotlinx.coroutines.flow.Flow

interface PodcastIndexRepository {
    fun search(query: String): Flow<NetworkResult<FeedList>>
    fun searchEpisodes(query: String): Flow<NetworkResult<EpisodeList>>
    fun getEpisodesByFeedId(id: Long): Flow<NetworkResult<EpisodeList>>
    fun getFeedByFeedId(id: Long): Flow<NetworkResult<Feed>>
    fun getEpisodeByEpisodeId(id: Long): Flow<NetworkResult<Episode>>
    fun getCategories(): Flow<NetworkResult<Categories>>
    fun trending(categoryId: Long): Flow<NetworkResult<FeedList>>
}