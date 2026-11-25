package com.calmperson.podcast_index.impl.repo

import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkErrorLogger
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.model.CategoryRemote
import com.calmperson.podcast_index.api.model.EpisodeRemote
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.podcast_index.impl.auth.RetrofitFactory.createRetrofit
import com.calmperson.podcast_index.impl.dto.CategoriesDto
import com.calmperson.podcast_index.impl.dto.EpisodeDto
import com.calmperson.podcast_index.impl.dto.EpisodeListDto
import com.calmperson.podcast_index.impl.dto.FeedDto
import com.calmperson.podcast_index.impl.dto.FeedListDto
import com.calmperson.podcast_index.impl.service.PodcastIndexService
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class PodcastIndexRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var service: PodcastIndexService
    private lateinit var logger: NetworkErrorLogger
    private lateinit var repository: PodcastIndexRepositoryImpl

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        service = createRetrofit(
            mockWebServer.url("/").toString()
        ).create(PodcastIndexService::class.java)

        logger = mockk(relaxed = true)

        repository = PodcastIndexRepositoryImpl(
            service = service,
            logger = logger
        )
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
    }

    private val json = Json {
        encodeDefaults = true
        explicitNulls = false
    }

    private inline fun <reified T> toJson(value: T): String {
        return json.encodeToString(value)
    }

    private data class RequestParams(
        val method: String,
        val path: String
    )

    private suspend fun <T> test200(
        responseBody: String,
        request: () -> Flow<NetworkResult<T>>,
        requestParams: RequestParams,
        response: T
    ) {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(responseBody)
        )

        val result = request.invoke().toList()

        assertEquals(NetworkResult.Loading, result[0])
        assertEquals(NetworkResult.Success(response), result[1])

        val request = mockWebServer.takeRequest()

        assertEquals(requestParams.method, request.method)
        assertEquals(requestParams.path, request.path)
    }

    @Test
    fun `searchFeeds returns success with mapped feeds`() = runTest {
        val responseBody = toJson(
            FeedListDto(
                status = true,
                description = "Success",
                feeds = listOf(
                    FeedListDto.Feed(
                        id = 1,
                        title = "Android Podcast",
                        author = "John Doe",
                        description = "Android development",
                        imageUrl = "https://example.com/image.jpg"
                    )
                ),
                count = 1
            )
        )

        test200(
            responseBody = responseBody,
            request = { repository.searchFeeds("android", 20) },
            requestParams = RequestParams(
                method = "GET",
                path = "/search/byterm?q=android&max=20"
            ),
            response = listOf(
                FeedRemote(
                    id = 1L,
                    title = "Android Podcast",
                    author = "John Doe",
                    description = "Android development",
                    artworkUrl = "https://example.com/image.jpg"
                )
            )
        )
    }

    @Test
    fun `searchEpisodes returns success with mapped episodes`() = runTest {
        val responseBody = toJson(
            EpisodeListDto(
                status = true,
                description = "Success",
                episodes = listOf(
                    EpisodeListDto.Episode(
                        id = 1,
                        title = "Android for Beginners",
                        description = "Description",
                        artworkUrl = "https://example.com/image.jpg",
                        sourceUrl = "https://example.com/source.mp3",
                        feedId = 10,
                        publishedAt = 1000,
                    )
                ),
                count = 1
            )
        )

        test200(
            responseBody = responseBody,
            request = { repository.searchEpisodes("android", 20) },
            requestParams = RequestParams(
                method = "GET",
                path = "/search/byperson?q=android&max=20"
            ),
            response = listOf(
                EpisodeRemote(
                    id = 1L,
                    title = "Android for Beginners",
                    description = "Description",
                    artworkUrl = "https://example.com/image.jpg",
                    sourceUrl = "https://example.com/source.mp3",
                    feedId = 10,
                    publishedAt = 1000.seconds,
                )
            )
        )
    }

    @Test
    fun `getEpisodesByFeedId returns success with mapped episodes`() = runTest {
        val responseBody = toJson(
            EpisodeListDto(
                status = true,
                description = "Success",
                episodes = listOf(
                    EpisodeListDto.Episode(
                        id = 1,
                        title = "First episode of Feed with id 1",
                        description = "Description",
                        artworkUrl = "https://example.com/image.jpg",
                        sourceUrl = "https://example.com/source.mp3",
                        feedId = 1,
                        publishedAt = 1000,
                    )
                ),
                count = 1
            )
        )

        test200(
            responseBody = responseBody,
            request = { repository.getEpisodesByFeedId(1, 10, null) },
            requestParams = RequestParams(
                method = "GET",
                path = "/episodes/byfeedid?id=1&max=10"
            ),
            response = listOf(
                EpisodeRemote(
                    id = 1L,
                    title = "First episode of Feed with id 1",
                    description = "Description",
                    artworkUrl = "https://example.com/image.jpg",
                    sourceUrl = "https://example.com/source.mp3",
                    feedId = 1,
                    publishedAt = 1000.seconds,
                )
            )
        )
    }

    @Test
    fun `getFeedByFeedId returns success with mapped feeds`() = runTest {
        val responseBody = toJson(
            FeedDto(
                status = true,
                description = "Success",
                feed = FeedDto.Data(
                    id = 1,
                    title = "Android Podcast",
                    author = "John Doe",
                    description = "Android development",
                    imageUrl = "https://example.com/image.jpg"
                )
            )
        )

        test200(
            responseBody = responseBody,
            request = { repository.getFeedByFeedId(1) },
            requestParams = RequestParams(
                method = "GET",
                path = "/podcasts/byfeedid?id=1"
            ),
            response = FeedRemote(
                id = 1,
                title = "Android Podcast",
                author = "John Doe",
                description = "Android development",
                artworkUrl = "https://example.com/image.jpg"
            )
        )
    }

    @Test
    fun `getEpisodeByEpisodeId returns success with mapped episodes`() = runTest {
        val responseBody = toJson(
            EpisodeDto(
                status = true,
                description = "Success",
                episode = EpisodeDto.Data(
                    id = 1,
                    title = "Android for Beginners",
                    description = "Description",
                    artworkUrl = "https://example.com/image.jpg",
                    sourceUrl = "https://example.com/source.mp3",
                    feedId = 1,
                    publishedAt = 1000,
                )
            )
        )

        test200(
            responseBody = responseBody,
            request = { repository.getEpisodeByEpisodeId(1) },
            requestParams = RequestParams(
                method = "GET",
                path = "/episodes/byid?id=1"
            ),
            response = EpisodeRemote(
                id = 1L,
                title = "Android for Beginners",
                description = "Description",
                artworkUrl = "https://example.com/image.jpg",
                sourceUrl = "https://example.com/source.mp3",
                feedId = 1,
                publishedAt = 1000.seconds,
            )
        )
    }

    @Test
    fun `getCategories returns success with mapped categories`() = runTest {
        val responseBody = toJson(
            CategoriesDto(
                status = true,
                description = "Success",
                categories = List(10) { index -> CategoriesDto.Category(id = index) }
            )
        )

        test200(
            responseBody = responseBody,
            request = { repository.getCategories() },
            requestParams = RequestParams(
                method = "GET",
                path = "/categories/list"
            ),
            response = List(10) { index -> CategoryRemote(id = index) }
        )
    }

    @Test
    fun `getTrendingByCategoryId returns success with mapped feeds`() = runTest {
        val responseBody = toJson(
            FeedListDto(
                status = true,
                description = "Success",
                feeds = listOf(
                    FeedListDto.Feed(
                        id = 1,
                        title = "Android Podcast",
                        author = "John Doe",
                        description = "Android development",
                        imageUrl = "https://example.com/image.jpg"
                    )
                ),
                count = 1
            )
        )

        test200(
            responseBody = responseBody,
            request = { repository.getTrendingByCategoryId(1, 20) },
            requestParams = RequestParams(
                method = "GET",
                path = "/podcasts/trending?cat=1&max=20"
            ),
            response = listOf(
                FeedRemote(
                    id = 1L,
                    title = "Android Podcast",
                    author = "John Doe",
                    description = "Android development",
                    artworkUrl = "https://example.com/image.jpg"
                )
            )
        )
    }

    private fun enqueueJson(body: String, code: Int = 200) {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(code)
                .setHeader("Content-Type", "application/json")
                .setBody(body)
        )
    }

    private fun assertError(
        result: List<NetworkResult<*>>,
        expected: NetworkError
    ) {
        assertEquals(2, result.size)
        assertEquals(NetworkResult.Loading, result[0])
        assertEquals(NetworkResult.Error(expected), result[1])
    }

    @Test
    fun `search returns http error when server responds with 404`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(404)
                .setStatus("HTTP/1.1 404 Client Error")
        )

        val result = repository.searchFeeds("android").toList()

        assertError(
            result,
            NetworkError.Http(
                code = 404,
                message = "Client Error"
            )
        )
    }

    @Test
    fun `search returns empty body error when server responds with 204`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(204)
        )

        val result = repository.searchFeeds("android").toList()

        assertError(
            result,
            NetworkError.EmptyBody(
                code = 204,
                message = "OK"
            )
        )
    }

    @Test
    fun `search returns api error when response status is false`() = runTest {
        enqueueJson(
            """
        {
            "status": false,
            "description": "Invalid search query",
            "feeds": [],
            "count": 0
        }
        """.trimIndent()
        )

        val result = repository.searchFeeds("android").toList()

        assertError(
            result,
            NetworkError.Api(
                description = "Invalid search query"
            )
        )
    }

    @Test
    fun `search returns serialization error when response contains invalid json`() = runTest {
        enqueueJson(
            """
        {
            "status": true,
            "feeds": [
        """.trimIndent()
        )

        val result = repository.searchFeeds("android").toList()

        assertError(
            result,
            NetworkError.Serialization
        )
    }

    @Test
    fun `search returns connection error when connection is interrupted`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setSocketPolicy(SocketPolicy.DISCONNECT_AT_START)
        )

        val result = repository.searchFeeds("android").toList()

        assertError(
            result,
            NetworkError.Connection
        )
    }

    @Test
    fun `search returns timeout error when server does not respond`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setSocketPolicy(SocketPolicy.NO_RESPONSE)
        )

        val result = repository.searchFeeds("android").toList()

        assertError(
            result,
            NetworkError.Timeout
        )
    }
}