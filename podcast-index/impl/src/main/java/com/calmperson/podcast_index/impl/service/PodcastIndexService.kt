package com.calmperson.podcast_index.impl.service

import com.calmperson.podcast_index.api.model.Categories
import com.calmperson.podcast_index.api.model.Episode
import com.calmperson.podcast_index.api.model.EpisodeList
import com.calmperson.podcast_index.api.model.Feed
import com.calmperson.podcast_index.api.model.FeedList
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PodcastIndexService {
    @GET("search/byterm")
    suspend fun search(@Query("q") query: String, @Query("max") max: Int): Response<FeedList>

    @GET("search/byperson")
    suspend fun searchEpisodes(@Query("q") query: String, @Query("max") max: Int): Response<EpisodeList>

    @GET("episodes/byfeedid")
    suspend fun getEpisodesByFeedId(@Query("id") id: Long, @Query("max") max: Int): Response<EpisodeList>

    @GET("podcasts/byfeedid")
    suspend fun getFeedByFeedId(@Query("id") id: Long): Response<Feed>

    @GET("episodes/byid")
    suspend fun getEpisodeByEpisodeId(@Query("id") id: Long): Response<Episode>

    @GET("categories/list")
    suspend fun getCategories(): Response<Categories>

    @GET("podcasts/trending")
    suspend fun getTrendingByCategoryId(@Query("cat") categoryId: Int, @Query("max") max: Int): Response<FeedList>
}