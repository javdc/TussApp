package com.javdc.tussapp.data.remote.util

import co.touchlab.kermit.Logger
import com.javdc.tussapp.common.util.tryOrNull
import com.javdc.tussapp.data.remote.model.GenericErrorDTO
import com.javdc.tussapp.domain.util.AsyncError
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.CancellationException

class RemoteErrorManager(
    private val json: Json,
) {

    inline fun <T> wrap(crossinline block: suspend () -> T): Flow<AsyncResult<T>> =
        flow {
            emit(AsyncResult.Loading())
            try {
                emit(AsyncResult.Success(block()))
            } catch (e: CancellationException) {
                // CancellationException should never be intercepted, throw it as-is
                throw e
            } catch (e: Exception) {
                emit(AsyncResult.Error(e.toAsyncError()))
            }
        }

    fun Exception.toAsyncError(): AsyncError {
        Logger.e("Caught exception in RemoteErrorManager wrappers", this, "RemoteErrorManager")
        return when (this) {
            is HttpException -> AsyncError.ServerError(
                code = code(),
                errorMessage = response()?.errorBody()?.getErrorMessage(),
            )
            is UnknownHostException -> AsyncError.ConnectionError
            is SocketTimeoutException -> AsyncError.TimeoutError
            is SerializationException -> AsyncError.DataParseError
            else -> AsyncError.UnknownError(this)
        }
    }

    private fun ResponseBody.getErrorMessage(): String? =
        tryOrNull(logException = false) {
            json.decodeFromString<GenericErrorDTO>(string()).message
        }
}
