package ru.practicum.android.diploma.domain.api

import ru.practicum.android.diploma.domain.models.SearchResult

interface VacancyRepository {

    suspend fun searchVacancies(
        text: String,
        page: Int = 1,
        salary: Int? = null,
        onlyWithSalary: Boolean? = null
    ): SearchResult
}
