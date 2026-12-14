package com.javdc.tussapp.domain.usecase

import com.javdc.tussapp.domain.model.BackupData
import com.javdc.tussapp.domain.model.SavedCard
import com.javdc.tussapp.domain.repository.BackupRepository
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.first

interface ExportBackupUseCase {
    suspend operator fun invoke(fileUri: String): AsyncResult<Unit>
}

class ExportBackupUseCaseImpl(
    private val getFavoriteStopsUseCase: GetFavoriteStopsUseCase,
    private val getCardsFromLocalUseCase: GetCardsFromLocalUseCase,
    private val backupRepository: BackupRepository,
) : ExportBackupUseCase {
    override suspend fun invoke(fileUri: String): AsyncResult<Unit> {
        val backupData = BackupData(
            favoriteStops = getFavoriteStopsUseCase().first().map { it.code },
            savedCards = getCardsFromLocalUseCase().first().map { card ->
                SavedCard(cardNumber = card.cardNumber, customName = card.customName)
            },
        )

        return backupRepository.writeBackupToFile(fileUri, backupData)
    }
}
