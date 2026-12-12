package ru.practicum.android.diploma.domain.models

sealed interface SearchResult {

    data class Success(val data: VacancySearchResult) : SearchResult

    data object NoInternet : SearchResult

    data object Error : SearchResult
}
