package ru.practicum.android.diploma.domain.impl

import kotlinx.coroutines.flow.Flow
import ru.practicum.android.diploma.domain.api.FavoritesInteractor
import ru.practicum.android.diploma.domain.api.FavoritesRepository
import ru.practicum.android.diploma.domain.models.Vacancy
import ru.practicum.android.diploma.domain.models.VacancyDetails

class FavoritesInteractorImpl(
    private val repository: FavoritesRepository
) : FavoritesInteractor {

    override suspend fun addToFavorites(vacancy: VacancyDetails) {
        repository.addToFavorites(vacancy)
    }

    override suspend fun removeFromFavorites(id: String) {
        repository.removeFromFavorites(id)
    }

    override fun getFavorites(): Flow<List<Vacancy>> {
        return repository.getFavorites()
    }

    override suspend fun isFavorite(id: String): Boolean {
        return repository.isFavorite(id)
    }

    override suspend fun getFavoriteVacancy(id: String): VacancyDetails? {
        return repository.getFavoriteVacancy(id)
    }
}
