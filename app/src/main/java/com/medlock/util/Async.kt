package com.medlock.util

/**
 * A generic sealed class that holds a loading signal or the result of an async operation.
 * Modeled after Google's official Android Architecture Samples.
 */
sealed class Async<out T> {
    object Loading : Async<Nothing>()

    data class Error(val errorMessage: String) : Async<Nothing>()

    data class Success<out T>(val data: T) : Async<T>()
}
