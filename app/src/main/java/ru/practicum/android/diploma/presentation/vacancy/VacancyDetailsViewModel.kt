package ru.practicum.android.diploma.presentation.vacancy

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import ru.practicum.android.diploma.domain.api.FavoritesInteractor
import ru.practicum.android.diploma.domain.api.VacancyDetailsInteractor
import ru.practicum.android.diploma.domain.models.VacancyDetails
import ru.practicum.android.diploma.domain.models.VacancyDetailsResult
import kotlin.coroutines.coroutineContext

class VacancyDetailsViewModel(
    private val interactor: VacancyDetailsInteractor,
    private val favoritesInteractor: FavoritesInteractor
) : ViewModel() {

    private val _state = MutableLiveData<VacancyDetailsState>(VacancyDetailsState.Idle)
    val state: LiveData<VacancyDetailsState> = _state

    private val _favoriteState = MutableLiveData(FavoriteButtonState())
    val favoriteState: LiveData<FavoriteButtonState> = _favoriteState

    private val _favoriteError = MutableLiveData(false)
    val favoriteError: LiveData<Boolean> = _favoriteError

    private var vacancyId: String? = null
    private var loadJob: Job? = null
    private var favoriteJob: Job? = null

    fun loadVacancyDetails(id: String) {
        if (vacancyId == id) return
        vacancyId = id
        requestDetails(id)
    }

    fun retry() {
        val id = vacancyId ?: return
        if (_state.value is VacancyDetailsState.Error && id.isNotBlank()) {
            requestDetails(id)
        }
    }

    private fun requestDetails(id: String) {
        loadJob?.cancel()
        favoriteJob?.cancel()
        _favoriteState.value = FavoriteButtonState()
        _favoriteError.value = false
        if (id.isBlank()) {
            loadJob = null
            _state.value = VacancyDetailsState.Error(VacancyDetailsState.ErrorType.OTHER)
            return
        }

        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            val result = interactor.getVacancyDetails(id)
            coroutineContext.ensureActive()
            handleResult(id, result)
        }
        loadJob = job
        _state.value = VacancyDetailsState.Loading
        job.start()
    }

    private suspend fun handleResult(id: String, result: VacancyDetailsResult) {
        when (result) {
            is VacancyDetailsResult.Success -> {
                _favoriteState.value = FavoriteButtonState(readFavoriteStatus(id))
                _state.value = VacancyDetailsState.Success(result.data)
            }
            VacancyDetailsResult.NoInternet -> loadOfflineDetails(id)
            VacancyDetailsResult.NotFound -> {
                storageOperation { favoritesInteractor.removeFromFavorites(id) }
                _state.value = VacancyDetailsState.Error(VacancyDetailsState.ErrorType.NOT_FOUND)
            }
            VacancyDetailsResult.Error -> {
                _state.value = VacancyDetailsState.Error(VacancyDetailsState.ErrorType.OTHER)
            }
        }
    }

    private suspend fun loadOfflineDetails(id: String) {
        val result = storageOperation { favoritesInteractor.getFavoriteVacancy(id) }
        val details = result.getOrNull()
        _state.value = when {
            result.isFailure -> VacancyDetailsState.Error(VacancyDetailsState.ErrorType.OTHER)
            details == null -> VacancyDetailsState.Error(VacancyDetailsState.ErrorType.NO_INTERNET)
            else -> {
                _favoriteState.value = FavoriteButtonState(isFavorite = true)
                VacancyDetailsState.Success(details, isOffline = true)
            }
        }
    }

    fun refreshFavoriteStatus() {
        val current = _state.value as? VacancyDetailsState.Success ?: return
        if (favoriteJob?.isActive == true || loadJob?.isActive == true) return
        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            _favoriteState.value = FavoriteButtonState(readFavoriteStatus(current.details.id))
        }
        favoriteJob = job
        _favoriteState.value = (_favoriteState.value ?: FavoriteButtonState()).copy(isUpdating = true)
        job.start()
    }

    fun toggleFavorite() {
        val current = _state.value as? VacancyDetailsState.Success ?: return
        val buttonState = _favoriteState.value ?: FavoriteButtonState()
        if (buttonState.isUpdating || favoriteJob?.isActive == true || loadJob?.isActive == true) return

        val isFavorite = buttonState.isFavorite
        if (isFavorite == null) {
            refreshFavoriteStatus()
        } else {
            startFavoriteUpdate(current.details, isFavorite)
        }
    }

    private fun startFavoriteUpdate(details: VacancyDetails, isFavorite: Boolean) {
        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            val result = storageOperation {
                if (isFavorite) {
                    favoritesInteractor.removeFromFavorites(details.id)
                } else {
                    favoritesInteractor.addToFavorites(details)
                }
            }
            val updated = if (result.isSuccess) !isFavorite else readFavoriteStatus(details.id)
            _favoriteState.value = FavoriteButtonState(updated)
        }
        favoriteJob = job
        _favoriteState.value = FavoriteButtonState(isFavorite, isUpdating = true)
        job.start()
    }

    private suspend fun readFavoriteStatus(id: String): Boolean? =
        storageOperation { favoritesInteractor.isFavorite(id) }.getOrNull()

    private suspend fun <T> storageOperation(block: suspend () -> T): Result<T> {
        val result = runCatching { block() }
        coroutineContext.ensureActive()
        result.onFailure { error ->
            if (error is CancellationException || error !is Exception) throw error
            _favoriteError.value = true
        }
        return result
    }

    fun onFavoriteErrorShown() {
        _favoriteError.value = false
    }
}
