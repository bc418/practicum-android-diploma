package ru.practicum.android.diploma.data.network

interface NetworkClient {

    suspend fun <T : Any> execute(request: suspend () -> T): NetworkResult<T>
}
