package com.javdc.tussapp.data.local.datasource

import com.javdc.tussapp.data.local.dao.FavoriteStopDAO
import com.javdc.tussapp.data.local.model.FavoriteStopDBO
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteStopLocalDataSourceTest {

    @Test
    fun `addStopsToFavorites inserts all stops in a single DAO call`() = runBlocking {
        /* Given */
        val favoriteStopDAO = mockk<FavoriteStopDAO> {
            coEvery { insertFavoriteStops(any()) } returns Unit
        }
        val dataSource: FavoriteStopLocalDataSource = FavoriteStopLocalDataSourceImpl(favoriteStopDAO)
        val favoriteStopsSlot = slot<List<FavoriteStopDBO>>()

        /* When */
        dataSource.addStopsToFavorites(listOf(78, 847, 1092))

        /* Then */
        coVerify(exactly = 1) { favoriteStopDAO.insertFavoriteStops(capture(favoriteStopsSlot)) }
        assertEquals(listOf(78, 847, 1092), favoriteStopsSlot.captured.map { it.code })
    }

    @Test
    fun `addStopsToFavorites does not call the DAO when the list is empty`() = runBlocking {
        /* Given */
        val favoriteStopDAO = mockk<FavoriteStopDAO>()
        val dataSource: FavoriteStopLocalDataSource = FavoriteStopLocalDataSourceImpl(favoriteStopDAO)

        /* When */
        dataSource.addStopsToFavorites(emptyList())

        /* Then */
        coVerify(exactly = 0) { favoriteStopDAO.insertFavoriteStops(any()) }
    }
}
