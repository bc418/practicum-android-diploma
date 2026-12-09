package ru.practicum.android.diploma.presentation.favorites

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import ru.practicum.android.diploma.domain.api.FavoritesInteractor

class FavoritesVacancyViewModel(
    private val interactor: FavoritesInteractor
) : ViewModel() {

    private val _state = MutableLiveData<FavoritesVacancyState>()
    val state: LiveData<FavoritesVacancyState> = _state
    private var loadJob: Job? = null

    init {
        loadFavorites()
    }

    fun retry() {
        if (_state.value == FavoritesVacancyState.Error) {
            loadFavorites()
        }
    }

    private fun loadFavorites() {
        loadJob?.cancel()
        var retries = 0L
        loadJob = flow { emitAll(interactor.getFavorites()) }
            .onStart { _state.value = FavoritesVacancyState.Loading }
            .onEach { vacancies ->
                retries = 0L
                _state.value = if (vacancies.isEmpty()) {
                    FavoritesVacancyState.Empty
                } else {
                    FavoritesVacancyState.Content(vacancies)
                }
            }
            .retryWhen { cause, _ ->
                if (cause is CancellationException || cause !is Exception) throw cause
                _state.value = FavoritesVacancyState.Error
                if (retries < MAX_RETRIES) {
                    retries++
                    delay(RETRY_DELAY_MS)
                    true
                } else {
                    false
                }
            }
            .catch { cause ->
                if (cause is CancellationException || cause !is Exception) throw cause
                _state.value = FavoritesVacancyState.Error
            }
            .launchIn(viewModelScope)
    }

    private companion object {
        const val MAX_RETRIES = 1L
        const val RETRY_DELAY_MS = 1000L
    }
}
