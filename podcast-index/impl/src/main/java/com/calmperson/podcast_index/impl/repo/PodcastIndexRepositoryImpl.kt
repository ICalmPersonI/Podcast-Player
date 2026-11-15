package com.calmperson.podcast_index.impl.repo

import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkErrorLogger
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.Categories
import com.calmperson.podcast_index.api.model.Episode
import com.calmperson.podcast_index.api.model.EpisodeList
import com.calmperson.podcast_index.api.model.Feed
import com.calmperson.podcast_index.api.model.FeedList
import com.calmperson.podcast_index.api.model.ApiResponse
import com.calmperson.podcast_index.impl.service.PodcastIndexService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

class PodcastIndexRepositoryImpl(
    private val service: PodcastIndexService,
    private val logger: NetworkErrorLogger
) : PodcastIndexRepository {

    override fun search(query: String, max: Int): Flow<NetworkResult<FeedList>> = request {
        service.search(query, max)
    }

    override fun searchEpisodes(query: String, max: Int): Flow<NetworkResult<EpisodeList>> = request {
        service.searchEpisodes(query, max)
    }

    override fun getEpisodesByFeedId(id: Long, max: Int): Flow<NetworkResult<EpisodeList>> = request {
        service.getEpisodesByFeedId(id, max)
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

    override fun trending(categoryId: Int, max: Int): Flow<NetworkResult<FeedList>> = request {
        service.getTrendingByCategoryId(categoryId, max)
    }

    private fun <T : ApiResponse> request(
        block: suspend () -> Response<T>
    ): Flow<NetworkResult<T>> = flow {
        emit(NetworkResult.Loading)

        try {
            val response = block()
            val body = response.body()

            when {
                !response.isSuccessful -> {
                    emit(
                        NetworkResult.Error(
                            NetworkError.Http(
                                code = response.code(),
                                message = response.message()
                            )
                        )
                    )
                }

                body == null -> {
                    emit(
                        NetworkResult.Error(
                            NetworkError.EmptyBody(
                                code = response.code(),
                                message = response.message()
                            )
                        )
                    )
                }

                !body.status -> {
                    emit(
                        NetworkResult.Error(
                            NetworkError.Api(body.description)
                        )
                    )
                }

                else -> emit(NetworkResult.Success(body))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(NetworkResult.Error(e.toNetworkError()))
        }
    }.flowOn(Dispatchers.IO)

    private fun Throwable.toNetworkError(): NetworkError {
        return when (this) {
            is SocketTimeoutException -> NetworkError.Timeout
            is HttpException -> NetworkError.Http(code(), message())
            is UnknownHostException,
            is IOException -> NetworkError.Connection
            is SerializationException -> NetworkError.Serialization
            else -> NetworkError.Unknown(this)
        }
    }

}