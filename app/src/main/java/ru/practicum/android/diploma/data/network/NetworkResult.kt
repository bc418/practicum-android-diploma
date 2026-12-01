package ru.practicum.android.diploma.data.network

import com.google.gson.JsonParseException
import retrofit2.HttpException
import java.io.IOException

sealed interface NetworkResult<out T> {

    data class Success<T>(val data: T) : NetworkResult<T>

    data object NoInternet : NetworkResult<Nothing>

    data class HttpError(val code: Int, val cause: HttpException) : NetworkResult<Nothing>

    data class ConnectionError(val cause: IOException) : NetworkResult<Nothing>

    data class InvalidResponse(val cause: JsonParseException) : NetworkResult<Nothing>
}
