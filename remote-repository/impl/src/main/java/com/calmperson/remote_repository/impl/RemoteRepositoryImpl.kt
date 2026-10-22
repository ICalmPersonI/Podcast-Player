package com.calmperson.remote_repository.impl

import com.calmperson.remote_repository.api.NetworkResult
import com.calmperson.remote_repository.api.RemoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class RemoteRepositoryImpl(
    private val service: PodcastIndexService
) : RemoteRepository {

    override fun search(query: String): Flow<NetworkResult<String>> = flow {
        emit(NetworkResult.Loading)
        try {
            val response = service.search(query)
            emit(NetworkResult.Success(response.string()))
        } catch (e: Exception) {
            emit(NetworkResult.Error(e))
        }
    }.flowOn(Dispatchers.IO)

}