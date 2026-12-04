package ru.practicum.android.diploma.data.network

import com.google.gson.JsonParseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class RetrofitNetworkClient(
    private val connectionChecker: NetworkConnectionChecker
) : NetworkClient {

    override suspend fun <T : Any> execute(request: suspend () -> T): NetworkResult<T> =
        withContext(Dispatchers.IO) {
            if (connectionChecker.isConnected()) {
                try {
                    NetworkResult.Success(request())
                } catch (e: HttpException) {
                    NetworkResult.HttpError(e.code(), e)
                } catch (e: JsonParseException) {
                    NetworkResult.InvalidResponse(e)
                } catch (e: IOException) {
                    NetworkResult.ConnectionError(e)
                }
            } else {
                NetworkResult.NoInternet
            }
        }
}
