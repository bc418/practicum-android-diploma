package ru.practicum.android.diploma.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.practicum.android.diploma.data.db.dao.FavoriteVacancyDao
import ru.practicum.android.diploma.data.mapper.FavoritesVacancyMapper
import ru.practicum.android.diploma.domain.api.FavoritesRepository
import ru.practicum.android.diploma.domain.models.Vacancy
import ru.practicum.android.diploma.domain.models.VacancyDetails

class FavoritesVacancyRepositoryImpl(
    private val dao: FavoriteVacancyDao,
    private val mapper: FavoritesVacancyMapper
) : FavoritesRepository {

    override suspend fun addToFavorites(vacancy: VacancyDetails) {
        dao.insertVacancy(mapper.mapToEntity(vacancy))
    }

    override suspend fun removeFromFavorites(id: String) {
        dao.deleteFavoriteVacancy(id)
    }

    override fun getFavorites(): Flow<List<Vacancy>> {
        return dao.getAllFavoriteVacancy()
            .map { entities -> mapper.mapToVacancyList(entities) }
    }

    override suspend fun isFavorite(id: String): Boolean {
        return dao.isFavorite(id)
    }

    override suspend fun getFavoriteVacancy(id: String): VacancyDetails? {
        return dao.getVacancyById(id)?.let { mapper.mapToVacancyDetails(it) }
    }

}
