package ru.practicum.android.diploma.presentation.search


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.practicum.android.diploma.domain.api.SearchInteractor
import ru.practicum.android.diploma.domain.models.SearchResult
import ru.practicum.android.diploma.domain.models.Vacancy
import ru.practicum.android.diploma.util.SEARCH_DEBOUNCE_DELAY

class SearchViewModel(
    private val interactor: SearchInteractor
) : ViewModel() {

    private val _state = MutableLiveData<SearchState>(SearchState.Idle)
    val state: LiveData<SearchState> = _state

    private var currentPage = 1
    private var maxPages = 1
    private var isNextPageLoading = false
    private val allVacancies = mutableListOf<Vacancy>()
    private var currentQuery = ""
    private var searchJob: Job? = null

    fun onQueryChanged(query: String) {
        if (query.isBlank()) {
            clearSearch()
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_DELAY)
            currentQuery = query
            searchVacancies(query, page = 1)
        }
    }

    private fun searchVacancies(query: String, page: Int) {
        if (page == 1) {
            _state.value = SearchState.Loading
            allVacancies.clear()
        }

        viewModelScope.launch {
            val result = interactor.searchVacancies(
                text = query,
                page = page,
                salary = null,
                onlyWithSalary = null
            )
            handleSearchResult(result, page)
        }
    }

    private fun handleSearchResult(result: SearchResult, page: Int) {
        when (result) {
            is SearchResult.Success -> {
                val data = result.data
                if (page == 1) {
                    allVacancies.clear()
                    currentPage = 1
                    maxPages = data.pages
                }
                allVacancies.addAll(data.items)
                if (allVacancies.isEmpty()) {
                    _state.value = SearchState.Empty
                } else {
                    _state.value = SearchState.Success(
                        vacancies = allVacancies.toList(),
                        pages = data.pages,
                        page = data.page,
                        found = data.found
                    )
                }
            }

            is SearchResult.NoInternet -> {
                if (page == 1) {
                    _state.value = SearchState.Error("Нет интернета")
                }
            }

            is SearchResult.Error -> {
                if (page == 1) {
                    _state.value = SearchState.Error("Произошла ошибка")
                }
            }
        }
        isNextPageLoading = false
    }

    fun loadNextPage() {
        if (isNextPageLoading) return
        if (currentPage >= maxPages) return

        isNextPageLoading = true
        searchVacancies(currentQuery, currentPage + 1)
    }

    fun clearSearch() {
        searchJob?.cancel()
        _state.value = SearchState.Idle
        allVacancies.clear()
        currentQuery = ""
        currentPage = 1
        maxPages = 1
    }

    override fun onCleared() {
        super.onCleared()
        searchJob?.cancel()
    }
}
