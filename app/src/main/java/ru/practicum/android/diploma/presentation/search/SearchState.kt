package ru.practicum.android.diploma.presentation.search

import ru.practicum.android.diploma.domain.models.Vacancy

sealed class SearchState {
    object Idle : SearchState()
    object Loading : SearchState()

    data class Success(
        val vacancies: List<Vacancy>,
        val pages: Int,
        val page: Int,
        val found: Int
    ) : SearchState()

    object Empty : SearchState()
    data class Error(val message: String) : SearchState()
}
