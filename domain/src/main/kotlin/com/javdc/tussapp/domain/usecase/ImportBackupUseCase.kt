package com.javdc.tussapp.domain.usecase

import com.javdc.tussapp.domain.model.ImportBackupResult
import com.javdc.tussapp.domain.repository.BackupRepository
import com.javdc.tussapp.domain.repository.FavoriteStopRepository
import com.javdc.tussapp.domain.util.AsyncError
import com.javdc.tussapp.domain.util.AsyncResult
import com.javdc.tussapp.domain.util.getOrNull
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.last

interface ImportBackupUseCase {
    suspend operator fun invoke(fileUri: String): AsyncResult<ImportBackupResult>
}

class ImportBackupUseCaseImpl(
    private val backupRepository: BackupRepository,
    private val favoriteStopRepository: FavoriteStopRepository,
    private val getCardAndSaveInLocalUseCase: GetCardAndSaveInLocalUseCase,
) : ImportBackupUseCase {
    override suspend fun invoke(fileUri: String): AsyncResult<ImportBackupResult> {
        val readResult = backupRepository.readBackupFromFile(fileUri)
        if (readResult is AsyncResult.Error) {
            return AsyncResult.Error(readResult.error)
        }
        val backupData = readResult.getOrNull() ?: return AsyncResult.Error(AsyncError.EmptyError)

        currentCoroutineContext().ensureActive()
        val favoriteStops = backupData.favoriteStops.distinct()
        if (favoriteStops.isNotEmpty()) {
            favoriteStopRepository.addStopsToFavorites(favoriteStops)
        }

        var hasCardFailure = false
        backupData.savedCards.distinctBy { it.cardNumber }.forEach { savedCard ->
            currentCoroutineContext().ensureActive()
            val result = getCardAndSaveInLocalUseCase(savedCard.cardNumber, savedCard.customName).last()
            if (result !is AsyncResult.Success) {
                hasCardFailure = true
            }
        }

        val importResult = if (hasCardFailure) ImportBackupResult.PARTIAL_SUCCESS else ImportBackupResult.SUCCESS
        return AsyncResult.Success(importResult)
    }
}
