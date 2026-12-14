package com.javdc.tussapp.data.repository

import com.javdc.tussapp.data.local.datasource.BackupDataSource
import com.javdc.tussapp.domain.model.BackupData
import com.javdc.tussapp.domain.repository.BackupRepository
import com.javdc.tussapp.domain.util.AsyncResult

class BackupRepositoryImpl(
    private val backupDataSource: BackupDataSource,
) : BackupRepository {

    override suspend fun writeBackupToFile(fileUri: String, data: BackupData): AsyncResult<Unit> =
        backupDataSource.writeBackup(fileUri, data)

    override suspend fun readBackupFromFile(fileUri: String): AsyncResult<BackupData> =
        backupDataSource.readBackup(fileUri)
}
