package ru.practicum.android.diploma.presentation.filter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ru.practicum.android.diploma.domain.api.FilterInteractor
import ru.practicum.android.diploma.domain.models.FilterParameters

class FilterViewModel(
    private val interactor: FilterInteractor
) : ViewModel() {

    private val _state = MutableLiveData(loadCurrentParameters())
    val state: LiveData<FilterState> = _state

    private val _navigation = MutableLiveData<Navigation?>(null)
    val navigation: LiveData<Navigation?> = _navigation

    private fun loadCurrentParameters(): FilterState {
        val parameters = interactor.getFilterParameters()
        return FilterState(
            salaryText = parameters.salary?.toString().orEmpty(),
            onlyWithSalary = parameters.onlyWithSalary
        )
    }

    fun updateSalary(text: String) {
        val current = _state.value ?: return
        if (text.isNotEmpty() && (text.toIntOrNull() == null || text.any { it !in '0'..'9' })) {
            _state.value = current
            return
        }
        saveState(current.copy(salaryText = text))
    }

    fun clearSalary() {
        updateSalary("")
    }

    fun updateOnlyWithSalary(onlyWithSalary: Boolean) {
        val current = _state.value ?: return
        saveState(current.copy(onlyWithSalary = onlyWithSalary))
    }

    private fun saveState(state: FilterState) {
        if (_state.value == state) return
        interactor.saveFilterParameters(
            FilterParameters(
                salary = state.salaryText.toIntOrNull(),
                onlyWithSalary = state.onlyWithSalary
            )
        )
        _state.value = state
    }

    fun reset() {
        interactor.clearFilterParameters()
        _state.value = FilterState()
    }

    fun applyFilters() {
        if (_state.value?.hasActiveFilters == true && _navigation.value == null) {
            _navigation.value = Navigation.APPLY
        }
    }

    fun onBackPressed() {
        if (_navigation.value == null) {
            _navigation.value = Navigation.BACK
        }
    }

    fun onNavigationHandled() {
        _navigation.value = null
    }

    enum class Navigation {
        APPLY,
        BACK
    }
}
