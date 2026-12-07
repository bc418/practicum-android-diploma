package ru.practicum.android.diploma.presentation.vacancy

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import ru.practicum.android.diploma.domain.api.VacancyDetailsInteractor
import ru.practicum.android.diploma.domain.models.VacancyDetailsResult
import kotlin.coroutines.coroutineContext

class VacancyDetailsViewModel(
    private val interactor: VacancyDetailsInteractor
) : ViewModel() {

    private val _state = MutableLiveData<VacancyDetailsState>(VacancyDetailsState.Idle)
    val state: LiveData<VacancyDetailsState> = _state

    private var vacancyId: String? = null
    private var loadJob: Job? = null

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
        if (id.isBlank()) {
            loadJob = null
            _state.value = VacancyDetailsState.Error(VacancyDetailsState.ErrorType.OTHER)
            return
        }

        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            val result = interactor.getVacancyDetails(id)
            coroutineContext.ensureActive()
            _state.value = handleResult(result)
        }
        loadJob = job
        _state.value = VacancyDetailsState.Loading
        job.start()
    }

    private fun handleResult(result: VacancyDetailsResult): VacancyDetailsState = when (result) {
        is VacancyDetailsResult.Success -> VacancyDetailsState.Success(result.data)
        VacancyDetailsResult.NoInternet -> VacancyDetailsState.Error(VacancyDetailsState.ErrorType.NO_INTERNET)
        VacancyDetailsResult.NotFound -> VacancyDetailsState.Error(VacancyDetailsState.ErrorType.NOT_FOUND)
        VacancyDetailsResult.Error -> VacancyDetailsState.Error(VacancyDetailsState.ErrorType.OTHER)
    }
}
