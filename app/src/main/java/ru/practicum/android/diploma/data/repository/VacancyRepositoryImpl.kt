package ru.practicum.android.diploma.data.repository

import ru.practicum.android.diploma.data.dto.VacancySearchRequest
import ru.practicum.android.diploma.data.dto.toQueryMap
import ru.practicum.android.diploma.data.mapper.VacancyMapper
import ru.practicum.android.diploma.data.network.NetworkClient
import ru.practicum.android.diploma.data.network.NetworkResult
import ru.practicum.android.diploma.data.network.VacancyApi
import ru.practicum.android.diploma.domain.api.VacancyRepository
import ru.practicum.android.diploma.domain.models.SearchResult

class VacancyRepositoryImpl(
    private val networkClient: NetworkClient,
    private val vacancyApi: VacancyApi,
    private val vacancyMapper: VacancyMapper
) : VacancyRepository {

    override suspend fun searchVacancies(
        text: String,
        page: Int,
        salary: Int?,
        onlyWithSalary: Boolean?
    ): SearchResult {
        val request = VacancySearchRequest(text, page, salary, onlyWithSalary)
        val result = networkClient.execute { vacancyApi.searchVacancies(request.toQueryMap()) }

        return when (result) {
            is NetworkResult.Success -> SearchResult.Success(vacancyMapper.mapToSearchResult(result.data))
            NetworkResult.NoInternet -> SearchResult.NoInternet
            is NetworkResult.HttpError,
            is NetworkResult.ConnectionError,
            is NetworkResult.InvalidResponse -> SearchResult.Error
        }
    }
}
