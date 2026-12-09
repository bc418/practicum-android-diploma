package ru.practicum.android.diploma.presentation.vacancy

import ru.practicum.android.diploma.domain.models.VacancyDetails

sealed class VacancyDetailsState {
    object Idle : VacancyDetailsState()
    object Loading : VacancyDetailsState()
    data class Success(
        val details: VacancyDetails,
        val isOffline: Boolean = false
    ) : VacancyDetailsState()
    data class Error(val reason: ErrorType) : VacancyDetailsState()

    enum class ErrorType {
        NO_INTERNET,
        NOT_FOUND,
        OTHER
    }
}
