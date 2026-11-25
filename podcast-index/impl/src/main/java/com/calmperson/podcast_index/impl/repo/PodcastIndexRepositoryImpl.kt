package com.calmperson.podcast_index.impl.repo

import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkErrorLogger
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.CategoryRemote
import com.calmperson.podcast_index.api.model.EpisodeRemote
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.podcast_index.impl.dto.ApiResponse
import com.calmperson.podcast_index.impl.map.CategoryMapper.toModel
import com.calmperson.podcast_index.impl.map.EpisodeMapper.toModel
import com.calmperson.podcast_index.impl.map.FeedMapper.toModel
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
import kotlin.time.Duration

class PodcastIndexRepositoryImpl(
    private val service: PodcastIndexService,
    private val logger: NetworkErrorLogger
) : PodcastIndexRepository {

    override fun searchFeeds(query: String, max: Int): Flow<NetworkResult<List<FeedRemote>>> = request(
        response = { service.searchFeeds(query, max) },
        map = { list -> list.toModel() }
    )

    override fun searchEpisodes(query: String, max: Int): Flow<NetworkResult<List<EpisodeRemote>>> = request(
        response = { service.searchEpisodes(query, max) },
        map = { list -> list.toModel() }
    )

    override fun getEpisodesByFeedId(id: Long, max: Int, since: Duration?): Flow<NetworkResult<List<EpisodeRemote>>> = request(
        response = { service.getEpisodesByFeedId(id, max, since?.inWholeSeconds) },
        map = { list -> list.toModel() }
    )

    override fun getFeedByFeedId(id: Long): Flow<NetworkResult<FeedRemote>> = request(
        response = { service.getFeedByFeedId(id) },
        map = { list -> list.toModel() }
    )

    override fun getEpisodeByEpisodeId(id: Long): Flow<NetworkResult<EpisodeRemote>> = request(
        response = { service.getEpisodeByEpisodeId(id) },
        map = { list -> list.toModel() }
    )

    override fun getCategories(): Flow<NetworkResult<List<CategoryRemote>>> = request(
        response = { service.getCategories() },
        map = { list -> list.toModel() }
    )

    override fun getTrendingByCategoryId(categoryId: Int, max: Int): Flow<NetworkResult<List<FeedRemote>>> = request(
        response = { service.getTrendingByCategoryId(categoryId, max) },
        map = { list -> list.toModel() }
    )

    private fun <T : ApiResponse, M> request(
        response: suspend () -> Response<T>,
        map: (T) -> M,
    ): Flow<NetworkResult<M>> = flow {
        emit(NetworkResult.Loading)

        try {
            val response = response.invoke()
            val body = response.body()

            when {
                !response.isSuccessful -> {
                    val error = NetworkError.Http(
                        code = response.code(),
                        message = response.message()
                    )
                    logger.log(error)
                    emit(NetworkResult.Error(error))
                }

                body == null -> {
                    val error = NetworkError.EmptyBody(
                        code = response.code(),
                        message = response.message()
                    )
                    logger.log(error)
                    emit(NetworkResult.Error(error))
                }

                !body.status -> {
                    val error = NetworkError.Api(body.description)
                    logger.log(error)
                    emit(NetworkResult.Error(error))
                }

                else -> emit(NetworkResult.Success(map.invoke(body)))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val error = e.toNetworkError()
            logger.log(error)
            emit(NetworkResult.Error(error))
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