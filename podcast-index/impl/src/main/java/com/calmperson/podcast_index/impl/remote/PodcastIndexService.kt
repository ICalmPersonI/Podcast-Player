package com.calmperson.podcast_index.impl.remote

import com.calmperson.podcast_index.api.PodcastSearchResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PodcastIndexService {
    @GET("search/byterm")
    suspend fun search(@Query("q") query: String): Response<PodcastSearchResponse>
}