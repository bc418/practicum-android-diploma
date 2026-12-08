package ru.practicum.android.diploma.data.repository

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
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
        try {
            dao.insertVacancy(mapper.mapToEntity(vacancy))
        } catch (e: Exception) {
            Log.e(TAG, "Не удалось добавить вакансию ${vacancy.id} в избранное", e)
            throw e
        }
    }

    override suspend fun removeFromFavorites(id: String) {
        try {
            dao.deleteFavoriteVacancy(id)
        } catch (e: Exception) {
            Log.e(TAG, "Не удалось удалить вакансию $id из избранного", e)
            throw e
        }
    }

    override fun getFavorites(): Flow<List<Vacancy>> {
        return dao.getAllFavoriteVacancy()
            .map { entities -> mapper.mapToVacancyList(entities) }
            .catch { e ->
                Log.e(TAG, "Не удалось загрузить избранное", e)
                emit(emptyList())
            }
    }

    override suspend fun isFavorite(id: String): Boolean {
        return try {
            dao.isFavorite(id)
        } catch (e: Exception) {
            Log.e(TAG, "Не удалось проверить, находится ли вакансия $id в избранном", e)
            false
        }
    }

    override suspend fun getFavoriteVacancy(id: String): VacancyDetails? {
        return try {
            dao.getVacancyById(id)?.let { mapper.mapToVacancyDetails(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Не удалось получить избранную вакансию $id", e)
            null
        }
    }

    private companion object {
        private const val TAG = "FavoritesRepository"
    }
}
