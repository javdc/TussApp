package com.javdc.tussapp.domain.repository

import com.javdc.tussapp.domain.model.BackupData
import com.javdc.tussapp.domain.util.AsyncResult

interface BackupRepository {
    suspend fun writeBackupToFile(fileUri: String, data: BackupData): AsyncResult<Unit>
    suspend fun readBackupFromFile(fileUri: String): AsyncResult<BackupData>
}
