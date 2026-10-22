package com.calmperson.remote_repository.impl

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface PodcastIndexService {
    @GET("/search/byterm")
    suspend fun search(@Query("q") query: String): ResponseBody
}