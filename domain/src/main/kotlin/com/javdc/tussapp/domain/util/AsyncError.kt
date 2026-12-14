package com.javdc.tussapp.domain.util

sealed class AsyncError {
    data object ConnectionError : AsyncError()
    data object TimeoutError : AsyncError()
    data object DataParseError : AsyncError()
    data class ServerError(val code: Int, val errorMessage: String?) : AsyncError()
    data object EmptyError : AsyncError()
    data class UnknownError(val errorThrown: Throwable? = null) : AsyncError()
    open class CustomError : AsyncError()
}
