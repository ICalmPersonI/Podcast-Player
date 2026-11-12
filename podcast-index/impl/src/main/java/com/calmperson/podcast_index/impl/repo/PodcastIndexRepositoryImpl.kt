package com.calmperson.podcast_index.impl.repo

import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.Categories
import com.calmperson.podcast_index.api.model.Episode
import com.calmperson.podcast_index.api.model.EpisodeList
import com.calmperson.podcast_index.api.model.Feed
import com.calmperson.podcast_index.api.model.FeedList
import com.calmperson.podcast_index.impl.service.PodcastIndexService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import retrofit2.Response

class PodcastIndexRepositoryImpl(
    private val service: PodcastIndexService
) : PodcastIndexRepository {

    override fun search(query: String): Flow<NetworkResult<FeedList>> = request {
        service.search(query)
    }

    override fun searchEpisodes(query: String): Flow<NetworkResult<EpisodeList>> = request {
        service.searchEpisodes(query)
    }

    override fun getEpisodesByFeedId(id: Long): Flow<NetworkResult<EpisodeList>> = request {
        service.getEpisodesByFeedId(id)
    }

    override fun getFeedByFeedId(id: Long): Flow<NetworkResult<Feed>> = request {
        service.getFeedByFeedId(id)
    }

    override fun getEpisodeByEpisodeId(id: Long): Flow<NetworkResult<Episode>> = request {
        service.getEpisodeByEpisodeId(id)
    }

    override fun getCategories(): Flow<NetworkResult<Categories>> = request {
        service.getCategories()
    }

    override fun trending(categoryId: Long): Flow<NetworkResult<FeedList>> = request {
        service.getTrendingByCategoryId(categoryId)
    }

    private fun <T> request(block: suspend () -> Response<T>): Flow<NetworkResult<T>> = flow {
        emit(NetworkResult.Loading)
        try {
            val response = block.invoke()
            val body = response.body() ?: throw IllegalStateException()
            emit(NetworkResult.Success(body))
        } catch (e: Exception) {
            emit(NetworkResult.Error(e))
        }
    }.flowOn(Dispatchers.IO)

}