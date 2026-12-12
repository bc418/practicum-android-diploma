package ru.practicum.android.diploma.presentation.favorites

import ru.practicum.android.diploma.domain.models.Vacancy

sealed class FavoritesVacancyState {
    object Loading : FavoritesVacancyState()
    data class Content(val vacancies: List<Vacancy>) : FavoritesVacancyState()
    object Empty : FavoritesVacancyState()
    object Error : FavoritesVacancyState()
}
