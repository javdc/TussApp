package com.javdc.tussapp.data

import com.javdc.tussapp.data.remote.di.RemoteModule
import com.javdc.tussapp.data.remote.util.RemoteErrorManager
import com.javdc.tussapp.domain.util.AsyncError
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.net.ConnectException

class RemoteErrorManagerTest {

    private val remoteErrorManager = RemoteErrorManager(RemoteModule.provideJson())

    @Test
    fun `RemoteErrorManager wrapper emits success when no exception is thrown`() {
        runBlocking {
            val asyncResult = remoteErrorManager.wrap {
                listOf<String>()
            }.last()

            assert(asyncResult is AsyncResult.Success)
        }
    }

    @Test
    fun `RemoteErrorManager wrapper emits error when exception is thrown`() {
        runBlocking {
            val asyncResult = remoteErrorManager.wrap {
                throw Exception()
            }.last()

            assert(asyncResult is AsyncResult.Error)
            assert((asyncResult as? AsyncResult.Error)?.error is AsyncError.UnknownError)
        }
    }

    @Test
    fun `RemoteErrorManager wrapper emits a loading at first`() {
        runBlocking {
            val asyncResult = remoteErrorManager.wrap {
                throw ConnectException()
            }.first()

            assert(asyncResult is AsyncResult.Loading)
        }
    }
}
