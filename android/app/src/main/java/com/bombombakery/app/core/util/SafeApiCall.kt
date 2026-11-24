package com.bombombakery.app.core.util

suspend inline fun <T> safeApiCall(crossinline block: suspend () -> T): Result<T> {
    return try {
        Result.success(block())
    } catch (e: Exception) {
        Result.failure(Exception(Formatters.parseError(e), e))
    }
}
