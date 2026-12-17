package ru.practicum.android.diploma.ui.vacancy

import ru.practicum.android.diploma.domain.models.Vacancy

sealed class VacancyListItem {
    data class VacancyItem(val vacancy: Vacancy) : VacancyListItem()
    object LoadingFooter : VacancyListItem()
}
