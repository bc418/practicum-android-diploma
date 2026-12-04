package ru.practicum.android.diploma.domain.impl

import ru.practicum.android.diploma.domain.api.SearchInteractor
import ru.practicum.android.diploma.domain.api.VacancyRepository
import ru.practicum.android.diploma.domain.models.SearchResult

class SearchInteractorImpl(
    private val repository: VacancyRepository
) : SearchInteractor {

    override suspend fun searchVacancies(
        text: String,
        page: Int,
        salary: Int?,
        onlyWithSalary: Boolean?
    ): SearchResult {
        return repository.searchVacancies(text, page, salary, onlyWithSalary)
    }
}
