package ru.practicum.android.diploma.domain.api

import kotlinx.coroutines.flow.Flow
import ru.practicum.android.diploma.domain.models.Vacancy
import ru.practicum.android.diploma.domain.models.VacancyDetails

interface FavoritesInteractor {

    suspend fun addToFavorites(vacancy: VacancyDetails)

    suspend fun removeFromFavorites(id: String)

    fun getFavorites(): Flow<List<Vacancy>>

    suspend fun isFavorite(id: String): Boolean

    suspend fun getFavoriteVacancy(id: String): VacancyDetails?
}
