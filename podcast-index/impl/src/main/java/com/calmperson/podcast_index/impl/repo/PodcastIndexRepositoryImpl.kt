package com.calmperson.podcast_index.impl.repo

import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.PodcastSearchResponse
import com.calmperson.podcast_index.impl.remote.PodcastIndexService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class PodcastIndexRepositoryImpl(
    private val service: PodcastIndexService
) : PodcastIndexRepository {

    override fun search(query: String): Flow<NetworkResult<List<PodcastSearchResponse.PodcastFeed>>> = flow {
        emit(NetworkResult.Loading)
        try {
            val response = service.search(query)
            val body = response.body() ?: throw IllegalStateException()
            emit(NetworkResult.Success(body.feeds!!))
        } catch (e: Exception) {
            throw e
            emit(NetworkResult.Error(e))
        }
    }.flowOn(Dispatchers.IO)

}