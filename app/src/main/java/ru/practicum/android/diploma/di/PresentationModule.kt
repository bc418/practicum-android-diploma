package ru.practicum.android.diploma.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.practicum.android.diploma.presentation.favorites.FavoritesVacancyViewModel
import ru.practicum.android.diploma.presentation.filter.FilterViewModel
import ru.practicum.android.diploma.presentation.search.SearchViewModel
import ru.practicum.android.diploma.presentation.vacancy.VacancyDetailsViewModel

val presentationModule = module {
    viewModel { SearchViewModel(get(), get()) }
    viewModel { VacancyDetailsViewModel(get(), get()) }
    viewModel { FavoritesVacancyViewModel(get()) }
    viewModel { FilterViewModel(get()) }
}
