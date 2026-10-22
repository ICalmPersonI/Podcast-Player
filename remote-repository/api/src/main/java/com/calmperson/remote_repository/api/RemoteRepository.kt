package com.calmperson.remote_repository.api

import kotlinx.coroutines.flow.Flow

interface RemoteRepository {
    fun search(query: String): Flow<NetworkResult<String>>
}