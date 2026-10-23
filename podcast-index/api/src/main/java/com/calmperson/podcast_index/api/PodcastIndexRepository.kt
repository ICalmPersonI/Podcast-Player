package com.calmperson.podcast_index.api

import kotlinx.coroutines.flow.Flow

interface PodcastIndexRepository {
    fun search(query: String): Flow<NetworkResult<List<PodcastSearchResponse.PodcastFeed>>>
}