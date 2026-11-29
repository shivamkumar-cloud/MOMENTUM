package com.example.momentum.core.common

/** A generic wrapper for async operations that may succeed or fail. */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Result<Nothing>()
    data object Loading : Result<Nothing>()
}

/** Convenience: execute a suspending block and wrap the outcome. */
suspend fun <T> runCatchingResult(block: suspend () -> T): Result<T> = try {
    Result.Success(block())
} catch (e: Exception) {
    Result.Error(e.message ?: "Unknown error", e)
}
