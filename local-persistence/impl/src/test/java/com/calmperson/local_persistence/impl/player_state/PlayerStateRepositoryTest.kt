package com.calmperson.local_persistence.impl.player_state

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.calmperson.local_persistence.api.PlayerStateRepository
import com.calmperson.local_persistence.impl.PlayerStateRepositoryImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files


class PlayerStateRepositoryTest {

    private lateinit var repository: PlayerStateRepository
    private lateinit var dataStoreScope: CoroutineScope
    private lateinit var tempDir: File

    @Before
    fun setup() {
        tempDir = Files.createTempDirectory("datastore-test").toFile()

        dataStoreScope = CoroutineScope(
            SupervisorJob() + Dispatchers.IO
        )

        val dataStore = PreferenceDataStoreFactory.create(
            scope = dataStoreScope,
            produceFile = {
                File(tempDir, "test.preferences_pb")
            }
        )

        repository = PlayerStateRepositoryImpl(dataStore)
    }

    @After
    fun teardown() {
        dataStoreScope.cancel()
        tempDir.deleteRecursively()
    }

    @Test
    fun `episode id is null initially`() = runTest {
        val result = repository.getEpisodeId().first()

        assertNull(result)
    }

    @Test
    fun `set episode id and retrieve it`() = runTest {
        val episodeId = 123L

        repository.setEpisodeId(episodeId)

        val result = repository.getEpisodeId().first()

        assertEquals(episodeId, result)
    }

    @Test
    fun `updating episode id replaces previous value`() = runTest {
        repository.setEpisodeId(100L)
        repository.setEpisodeId(200L)

        val result = repository.getEpisodeId().first()

        assertEquals(200L, result)
    }
}
