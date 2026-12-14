package com.javdc.tussapp.domain

import com.javdc.tussapp.domain.model.BackupData
import com.javdc.tussapp.domain.model.Card
import com.javdc.tussapp.domain.model.FavoriteStop
import com.javdc.tussapp.domain.model.ImportBackupResult
import com.javdc.tussapp.domain.model.SavedCard
import com.javdc.tussapp.domain.repository.BackupRepository
import com.javdc.tussapp.domain.repository.FavoriteStopRepository
import com.javdc.tussapp.domain.usecase.ExportBackupUseCase
import com.javdc.tussapp.domain.usecase.ExportBackupUseCaseImpl
import com.javdc.tussapp.domain.usecase.GetCardAndSaveInLocalUseCase
import com.javdc.tussapp.domain.usecase.GetCardsFromLocalUseCase
import com.javdc.tussapp.domain.usecase.GetFavoriteStopsUseCase
import com.javdc.tussapp.domain.usecase.ImportBackupUseCase
import com.javdc.tussapp.domain.usecase.ImportBackupUseCaseImpl
import com.javdc.tussapp.domain.util.AsyncError
import com.javdc.tussapp.domain.util.AsyncResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupUseCaseTest {

    private fun fakeCard(
        cardNumber: Long,
        customName: String?,
    ) = Card(
        cardNumber = cardNumber,
        customName = customName,
        serialNumber = 42L,
        cardType = null,
        passName = "Bonobus",
        lastOperation = null,
        validFrom = null,
        validTo = null,
        extensionFrom = null,
        extensionTo = null,
        eurosBalance = 1.5f,
        tripsBalance = 3,
        resultCode = null,
        alertCode = null,
        expiry = null,
    )

    @Test
    fun `ExportBackupUseCase writes the favorite stops and saved cards from local to the file`() = runBlocking {
        /* Given */
        val getFavoriteStopsUseCase = mockk<GetFavoriteStopsUseCase>()
        coEvery { getFavoriteStopsUseCase() } returns
            flowOf(listOf(FavoriteStop(78), FavoriteStop(847), FavoriteStop(1092)))
        val getCardsFromLocalUseCase = mockk<GetCardsFromLocalUseCase>()
        coEvery { getCardsFromLocalUseCase() } returns
            flowOf(
                listOf(
                    fakeCard(cardNumber = 123412341234L, customName = "Home card"),
                    fakeCard(cardNumber = 987654321098L, customName = null),
                ),
            )
        val backupRepository = mockk<BackupRepository> {
            coEvery { writeBackupToFile(any(), any()) } returns AsyncResult.Success(Unit)
        }
        val exportBackupUseCase: ExportBackupUseCase =
            ExportBackupUseCaseImpl(getFavoriteStopsUseCase, getCardsFromLocalUseCase, backupRepository)

        /* When */
        val result = exportBackupUseCase("content://backup.json")

        /* Then */
        assertTrue(result is AsyncResult.Success)
        coVerify(exactly = 1) {
            backupRepository.writeBackupToFile(
                "content://backup.json",
                BackupData(
                    favoriteStops = listOf(78, 847, 1092),
                    savedCards = listOf(
                        SavedCard(cardNumber = 123412341234L, customName = "Home card"),
                        SavedCard(cardNumber = 987654321098L, customName = null),
                    ),
                ),
            )
        }
    }

    @Test
    fun `ExportBackupUseCase returns the error when writing the file fails`() = runBlocking {
        /* Given */
        val getFavoriteStopsUseCase = mockk<GetFavoriteStopsUseCase>()
        coEvery { getFavoriteStopsUseCase() } returns flowOf(emptyList())
        val getCardsFromLocalUseCase = mockk<GetCardsFromLocalUseCase>()
        coEvery { getCardsFromLocalUseCase() } returns flowOf(emptyList())
        val backupRepository = mockk<BackupRepository> {
            coEvery { writeBackupToFile(any(), any()) } returns AsyncResult.Error(AsyncError.UnknownError())
        }
        val exportBackupUseCase: ExportBackupUseCase =
            ExportBackupUseCaseImpl(getFavoriteStopsUseCase, getCardsFromLocalUseCase, backupRepository)

        /* When */
        val result = exportBackupUseCase("content://backup.json")

        /* Then */
        assertTrue(result is AsyncResult.Error)
        assertTrue((result as AsyncResult.Error).error is AsyncError.UnknownError)
    }

    @Test
    fun `ImportBackupUseCase adds all favorite stops at once and saves each card`() = runBlocking {
        /* Given */
        val backupRepository = mockk<BackupRepository> {
            coEvery { readBackupFromFile(any()) } returns
                AsyncResult.Success(
                    BackupData(
                        favoriteStops = listOf(78, 847, 1092),
                        savedCards = listOf(
                            SavedCard(cardNumber = 111L, customName = "Home card"),
                            SavedCard(cardNumber = 222L, customName = null),
                        ),
                    ),
                )
        }
        val favoriteStopRepository = mockk<FavoriteStopRepository> {
            coEvery { addStopsToFavorites(any()) } returns Unit
        }
        val getCardAndSaveInLocalUseCase = mockk<GetCardAndSaveInLocalUseCase>()
        coEvery { getCardAndSaveInLocalUseCase(any(), any()) } returns
            flowOf(AsyncResult.Loading(), AsyncResult.Success(Unit))
        val importBackupUseCase: ImportBackupUseCase =
            ImportBackupUseCaseImpl(backupRepository, favoriteStopRepository, getCardAndSaveInLocalUseCase)

        /* When */
        val result = importBackupUseCase("content://backup.json")

        /* Then */
        assertTrue(result is AsyncResult.Success)
        assertEquals(ImportBackupResult.SUCCESS, (result as AsyncResult.Success).data)
        coVerify(exactly = 1) { backupRepository.readBackupFromFile("content://backup.json") }
        coVerify(exactly = 1) { favoriteStopRepository.addStopsToFavorites(listOf(78, 847, 1092)) }
        coVerify(exactly = 1) { getCardAndSaveInLocalUseCase(111L, "Home card") }
        coVerify(exactly = 1) { getCardAndSaveInLocalUseCase(222L, null) }
    }

    @Test
    fun `ImportBackupUseCase returns a partial success when a card cannot be saved`() = runBlocking {
        /* Given */
        val backupRepository = mockk<BackupRepository> {
            coEvery { readBackupFromFile(any()) } returns
                AsyncResult.Success(
                    BackupData(
                        favoriteStops = listOf(78),
                        savedCards = listOf(
                            SavedCard(cardNumber = 111L, customName = null),
                            SavedCard(cardNumber = 222L, customName = null),
                        ),
                    ),
                )
        }
        val favoriteStopRepository = mockk<FavoriteStopRepository> {
            coEvery { addStopsToFavorites(any()) } returns Unit
        }
        val getCardAndSaveInLocalUseCase = mockk<GetCardAndSaveInLocalUseCase>()
        coEvery { getCardAndSaveInLocalUseCase(111L, any()) } returns flowOf(AsyncResult.Success(Unit))
        coEvery { getCardAndSaveInLocalUseCase(222L, any()) } returns
            flowOf(AsyncResult.Loading(), AsyncResult.Error(AsyncError.ConnectionError))
        val importBackupUseCase: ImportBackupUseCase =
            ImportBackupUseCaseImpl(backupRepository, favoriteStopRepository, getCardAndSaveInLocalUseCase)

        /* When */
        val result = importBackupUseCase("content://backup.json")

        /* Then */
        assertTrue(result is AsyncResult.Success)
        assertEquals(ImportBackupResult.PARTIAL_SUCCESS, (result as AsyncResult.Success).data)
        coVerify(exactly = 1) { favoriteStopRepository.addStopsToFavorites(listOf(78)) }
        coVerify(exactly = 1) { getCardAndSaveInLocalUseCase(111L, null) }
    }

    @Test
    fun `ImportBackupUseCase ignores duplicated favorite stops and cards`() = runBlocking {
        /* Given */
        val backupRepository = mockk<BackupRepository> {
            coEvery { readBackupFromFile(any()) } returns
                AsyncResult.Success(
                    BackupData(
                        favoriteStops = listOf(78, 78),
                        savedCards = listOf(
                            SavedCard(cardNumber = 111L, customName = null),
                            SavedCard(cardNumber = 111L, customName = null),
                        ),
                    ),
                )
        }
        val favoriteStopRepository = mockk<FavoriteStopRepository> {
            coEvery { addStopsToFavorites(any()) } returns Unit
        }
        val getCardAndSaveInLocalUseCase = mockk<GetCardAndSaveInLocalUseCase>()
        coEvery { getCardAndSaveInLocalUseCase(any(), any()) } returns flowOf(AsyncResult.Success(Unit))
        val importBackupUseCase: ImportBackupUseCase =
            ImportBackupUseCaseImpl(backupRepository, favoriteStopRepository, getCardAndSaveInLocalUseCase)

        /* When */
        val result = importBackupUseCase("content://backup.json")

        /* Then */
        assertTrue(result is AsyncResult.Success)
        coVerify(exactly = 1) { favoriteStopRepository.addStopsToFavorites(listOf(78)) }
        coVerify(exactly = 1) { getCardAndSaveInLocalUseCase(111L, null) }
    }

    @Test
    fun `ImportBackupUseCase does not add favorite stops when the list is empty`() = runBlocking {
        /* Given */
        val backupRepository = mockk<BackupRepository> {
            coEvery { readBackupFromFile(any()) } returns
                AsyncResult.Success(BackupData(favoriteStops = emptyList(), savedCards = emptyList()))
        }
        val favoriteStopRepository = mockk<FavoriteStopRepository>()
        val getCardAndSaveInLocalUseCase = mockk<GetCardAndSaveInLocalUseCase>()
        val importBackupUseCase: ImportBackupUseCase =
            ImportBackupUseCaseImpl(backupRepository, favoriteStopRepository, getCardAndSaveInLocalUseCase)

        /* When */
        val result = importBackupUseCase("content://backup.json")

        /* Then */
        assertTrue(result is AsyncResult.Success)
        assertEquals(ImportBackupResult.SUCCESS, (result as AsyncResult.Success).data)
        coVerify(exactly = 0) { favoriteStopRepository.addStopsToFavorites(any()) }
        coVerify(exactly = 0) { getCardAndSaveInLocalUseCase(any(), any()) }
    }

    @Test
    fun `ImportBackupUseCase returns the read error and writes nothing`() = runBlocking {
        /* Given */
        val backupRepository = mockk<BackupRepository> {
            coEvery { readBackupFromFile("content://unreadable.json") } returns
                AsyncResult.Error(AsyncError.UnknownError())
            coEvery { readBackupFromFile("content://empty.json") } returns AsyncResult.Error(AsyncError.EmptyError)
            coEvery { readBackupFromFile("content://malformed.json") } returns
                AsyncResult.Error(AsyncError.DataParseError)
        }
        val favoriteStopRepository = mockk<FavoriteStopRepository>()
        val getCardAndSaveInLocalUseCase = mockk<GetCardAndSaveInLocalUseCase>()
        val importBackupUseCase: ImportBackupUseCase =
            ImportBackupUseCaseImpl(backupRepository, favoriteStopRepository, getCardAndSaveInLocalUseCase)

        /* When */
        val unreadableResult = importBackupUseCase("content://unreadable.json")
        val emptyResult = importBackupUseCase("content://empty.json")
        val malformedResult = importBackupUseCase("content://malformed.json")

        /* Then */
        assertTrue(unreadableResult is AsyncResult.Error)
        assertTrue((unreadableResult as AsyncResult.Error).error is AsyncError.UnknownError)
        assertTrue(emptyResult is AsyncResult.Error)
        assertTrue((emptyResult as AsyncResult.Error).error is AsyncError.EmptyError)
        assertTrue(malformedResult is AsyncResult.Error)
        assertTrue((malformedResult as AsyncResult.Error).error is AsyncError.DataParseError)
        coVerify(exactly = 0) { favoriteStopRepository.addStopsToFavorites(any()) }
        coVerify(exactly = 0) { getCardAndSaveInLocalUseCase(any(), any()) }
    }
}
