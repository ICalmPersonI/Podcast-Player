package com.calmperson.podcast_index.impl.repo

import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.Episodes
import com.calmperson.podcast_index.api.model.FeedList
import com.calmperson.podcast_index.impl.remote.PodcastIndexService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class PodcastIndexRepositoryImpl(
    private val service: PodcastIndexService
) : PodcastIndexRepository {

    override fun search(query: String): Flow<NetworkResult<FeedList>> = flow {
        emit(NetworkResult.Loading)
        try {
            val response = service.search(query)
            val body = response.body() ?: throw IllegalStateException()
            emit(NetworkResult.Success(body))
        } catch (e: Exception) {
            emit(NetworkResult.Error(e))
        }
    }.flowOn(Dispatchers.IO)

    override fun getEpisodesByFeedId(id: Long): Flow<NetworkResult<Episodes>> = flow {
        emit(NetworkResult.Loading)
        try {
            val response = service.getEpisodesByFeedId(id)
            val body = response.body() ?: throw IllegalStateException()
            emit(NetworkResult.Success(body))
        } catch (e: Exception) {
            emit(NetworkResult.Error(e))
        }
    }.flowOn(Dispatchers.IO)

}