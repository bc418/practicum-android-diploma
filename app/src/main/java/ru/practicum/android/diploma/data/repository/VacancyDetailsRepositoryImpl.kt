package ru.practicum.android.diploma.data.repository

import ru.practicum.android.diploma.data.mapper.VacancyDetailsMapper
import ru.practicum.android.diploma.data.network.NetworkClient
import ru.practicum.android.diploma.data.network.NetworkResult
import ru.practicum.android.diploma.data.network.VacancyApi
import ru.practicum.android.diploma.domain.api.VacancyDetailsRepository
import ru.practicum.android.diploma.domain.models.VacancyDetailsResult

class VacancyDetailsRepositoryImpl(
    private val networkClient: NetworkClient,
    private val vacancyApi: VacancyApi,
    private val vacancyDetailsMapper: VacancyDetailsMapper
) : VacancyDetailsRepository {

    override suspend fun getVacancyDetails(id: String): VacancyDetailsResult {
        val result = networkClient.execute { vacancyApi.getVacancyDetails(id) }

        return when (result) {
            is NetworkResult.Success -> VacancyDetailsResult.Success(
                vacancyDetailsMapper.map(result.data)
            )

            NetworkResult.NoInternet -> VacancyDetailsResult.NoInternet

            is NetworkResult.HttpError -> {
                if (result.code == HTTP_NOT_FOUND) {
                    VacancyDetailsResult.NotFound
                } else {
                    VacancyDetailsResult.Error
                }
            }

            is NetworkResult.ConnectionError -> VacancyDetailsResult.Error
            is NetworkResult.InvalidResponse -> VacancyDetailsResult.Error
        }
    }

    private companion object {
        private const val HTTP_NOT_FOUND = 404
    }
}
