package ru.practicum.android.diploma.presentation.search

import ru.practicum.android.diploma.domain.models.Vacancy

sealed class SearchState {
    object Idle : SearchState()
    object Pending : SearchState()
    object Loading : SearchState()

    data class Success(
        val vacancies: List<Vacancy>,
        val pages: Int,
        val page: Int,
        val found: Int,
        val isNextPageLoading: Boolean = false,
        val nextPageError: ErrorType? = null
    ) : SearchState() {
        val hasNextPage: Boolean
            get() = page < pages
    }

    object Empty : SearchState()
    data class Error(val reason: ErrorType) : SearchState()

    enum class ErrorType {
        NO_INTERNET,
        OTHER
    }
}
