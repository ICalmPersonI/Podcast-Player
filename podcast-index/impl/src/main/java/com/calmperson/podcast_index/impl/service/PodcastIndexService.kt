package com.calmperson.podcast_index.impl.service

import com.calmperson.podcast_index.impl.dto.CategoriesDto
import com.calmperson.podcast_index.impl.dto.EpisodeDto
import com.calmperson.podcast_index.impl.dto.EpisodeListDto
import com.calmperson.podcast_index.impl.dto.FeedDto
import com.calmperson.podcast_index.impl.dto.FeedListDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PodcastIndexService {
    @GET("search/byterm")
    suspend fun searchFeeds(@Query("q") query: String, @Query("max") max: Int): Response<FeedListDto>

    @GET("search/byperson")
    suspend fun searchEpisodes(@Query("q") query: String, @Query("max") max: Int): Response<EpisodeListDto>

    @GET("episodes/byfeedid")
    suspend fun getEpisodesByFeedId(@Query("id") id: Long, @Query("max") max: Int, @Query("since") since: Long?): Response<EpisodeListDto>

    @GET("podcasts/byfeedid")
    suspend fun getFeedByFeedId(@Query("id") id: Long): Response<FeedDto>

    @GET("episodes/byid")
    suspend fun getEpisodeByEpisodeId(@Query("id") id: Long): Response<EpisodeDto>

    @GET("categories/list")
    suspend fun getCategories(): Response<CategoriesDto>

    @GET("podcasts/trending")
    suspend fun getTrendingByCategoryId(@Query("cat") categoryId: Int, @Query("max") max: Int): Response<FeedListDto>
}