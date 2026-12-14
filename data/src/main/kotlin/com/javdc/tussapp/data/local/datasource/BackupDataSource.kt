package com.javdc.tussapp.data.local.datasource

import android.content.Context
import androidx.core.net.toUri
import co.touchlab.kermit.Logger
import com.javdc.tussapp.data.local.mapper.toDTO
import com.javdc.tussapp.data.local.mapper.toDomain
import com.javdc.tussapp.data.local.model.BackupDataDTO
import com.javdc.tussapp.domain.model.BackupData
import com.javdc.tussapp.domain.util.AsyncError
import com.javdc.tussapp.domain.util.AsyncResult
import com.javdc.tussapp.domain.util.getOrNull
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException

interface BackupDataSource {
    suspend fun writeBackup(fileUri: String, data: BackupData): AsyncResult<Unit>
    suspend fun readBackup(fileUri: String): AsyncResult<BackupData>
}

class BackupDataSourceImpl(
    private val context: Context,
    private val json: Json,
) : BackupDataSource {

    override suspend fun writeBackup(fileUri: String, data: BackupData): AsyncResult<Unit> =
        withContext(Dispatchers.IO) {
            if (fileUri.isBlank()) {
                return@withContext AsyncResult.Error(
                    AsyncError.UnknownError(IllegalArgumentException("fileUri must not be blank")),
                )
            }
            val encodeResult = encodeBackupToJson(data)
            if (encodeResult is AsyncResult.Error) {
                return@withContext AsyncResult.Error(encodeResult.error)
            }
            val jsonText = encodeResult.getOrNull() ?: return@withContext AsyncResult.Error(AsyncError.EmptyError)
            try {
                val outputStream = context.contentResolver.openOutputStream(fileUri.toUri())
                    ?: throw IOException("Could not open output stream for $fileUri")
                outputStream.use { it.write(jsonText.toByteArray()) }
                AsyncResult.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AsyncResult.Error(AsyncError.UnknownError(e))
            }
        }

    override suspend fun readBackup(fileUri: String): AsyncResult<BackupData> =
        withContext(Dispatchers.IO) {
            if (fileUri.isBlank()) {
                return@withContext AsyncResult.Error(
                    AsyncError.UnknownError(IllegalArgumentException("fileUri must not be blank")),
                )
            }
            try {
                val inputStream = context.contentResolver.openInputStream(fileUri.toUri())
                    ?: throw IOException("Could not open input stream for $fileUri")
                val jsonText = inputStream.bufferedReader().use { it.readText() }
                decodeBackupFromJson(jsonText)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AsyncResult.Error(AsyncError.UnknownError(e))
            }
        }

    private fun encodeBackupToJson(data: BackupData): AsyncResult<String> =
        try {
            AsyncResult.Success(json.encodeToString(data.toDTO()))
        } catch (e: Exception) {
            Logger.e("Failed to encode backup data to JSON", e)
            AsyncResult.Error(
                error = when (e) {
                    is SerializationException -> AsyncError.DataParseError
                    else -> AsyncError.UnknownError(e)
                },
            )
        }

    private fun decodeBackupFromJson(json: String): AsyncResult<BackupData> {
        val dto = try {
            this.json.decodeFromString<BackupDataDTO>(json)
        } catch (e: Exception) {
            Logger.e("Failed to decode backup data from JSON", e)
            return AsyncResult.Error(
                error = when (e) {
                    is SerializationException -> AsyncError.DataParseError
                    else -> AsyncError.UnknownError(e)
                },
            )
        }

        if (dto.favoriteStops == null && dto.savedCards == null) {
            return AsyncResult.Error(AsyncError.EmptyError)
        }

        return AsyncResult.Success(dto.toDomain())
    }
}
