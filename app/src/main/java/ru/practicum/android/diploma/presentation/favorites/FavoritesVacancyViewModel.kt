package ru.practicum.android.diploma.presentation.favorites

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import ru.practicum.android.diploma.domain.api.FavoritesInteractor

class FavoritesVacancyViewModel(
    private val interactor: FavoritesInteractor
) : ViewModel() {

    private val _state = MutableLiveData<FavoritesVacancyState>()
    val state: LiveData<FavoritesVacancyState> = _state

    init {
        loadFavorites()
    }

    private fun loadFavorites() {
        interactor.getFavorites()
            .onStart { _state.value = FavoritesVacancyState.Loading }
            .onEach { vacancies ->
                if (vacancies.isEmpty()) {
                    _state.value = FavoritesVacancyState.Empty
                } else {
                    _state.value = FavoritesVacancyState.Content(vacancies)
                }
            }
            .catch {
                _state.value = FavoritesVacancyState.Error
            }
            .launchIn(viewModelScope)
    }
}
