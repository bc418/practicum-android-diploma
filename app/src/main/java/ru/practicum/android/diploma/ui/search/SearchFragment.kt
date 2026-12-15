package ru.practicum.android.diploma.ui.search

import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.practicum.android.diploma.R
import ru.practicum.android.diploma.databinding.FragmentSearchBinding
import ru.practicum.android.diploma.presentation.search.SearchState
import ru.practicum.android.diploma.presentation.search.SearchViewModel
import ru.practicum.android.diploma.ui.filter.FilterFragment
import ru.practicum.android.diploma.ui.vacancy.PaginationScrollListener
import ru.practicum.android.diploma.ui.vacancy.VacancyAdapter
import ru.practicum.android.diploma.ui.vacancy.VacancyDetailsFragment

class SearchFragment : Fragment(R.layout.fragment_search) {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel by viewModel<SearchViewModel>()
    private val paginationScrollListener = PaginationScrollListener {
        viewModel.loadNextPage()
    }
    private val vacancyAdapter = VacancyAdapter { vacancy ->
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.searchFragment) {
            hideKeyboard()
            val arguments = Bundle().apply { putString(VacancyDetailsFragment.VACANCY_ID_ARG, vacancy.id) }
            navController.navigate(R.id.action_searchFragment_to_vacancyDetailsFragment, arguments)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSearchBinding.bind(view)
        setupRecyclerView()
        setupSearchInput()
        setupFiltersButton()
        observeFiltersApplied()
        viewModel.state.observe(viewLifecycleOwner, ::render)
        viewModel.hasActiveFilters.observe(viewLifecycleOwner, ::updateFilterIcon)
    }

    private fun observeFiltersApplied() {
        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<Boolean>(
            FilterFragment.FILTERS_APPLIED
        )?.observe(viewLifecycleOwner) { applied ->
            if (applied == true) {
                viewModel.applyFilters()
                findNavController().currentBackStackEntry?.savedStateHandle?.remove<Boolean>(
                    FilterFragment.FILTERS_APPLIED
                )
            }
        }
    }

    private fun setupFiltersButton() {
        binding.filterButton.setOnClickListener {
            hideKeyboard()
            findNavController().navigate(R.id.action_searchFragment_to_filterFragment)
        }
    }

    private fun updateFilterIcon(hasActiveFilters: Boolean) {
        if (hasActiveFilters) {
            binding.filterButton.setImageResource(R.drawable.ic_search_filter_on_24px)
        } else {
            binding.filterButton.setImageResource(R.drawable.ic_search_filter_24px)
        }
    }

    private fun setupRecyclerView() {
        vacancyAdapter.stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        binding.recyclerView.adapter = vacancyAdapter
        binding.recyclerView.addOnScrollListener(paginationScrollListener)
    }

    private fun setupSearchInput() {
        val input = binding.searchInputEditText
        val hint = getText(R.string.search_hint)
        val focusedHint = SpannableString(hint).apply {
            val margin = resources.getDimensionPixelSize(R.dimen.search_cursor_width)
            setSpan(LeadingMarginSpan.Standard(margin), 0, length, Spanned.SPAN_PARAGRAPH)
        }
        input.hint = if (input.hasFocus()) focusedHint else hint
        input.setOnFocusChangeListener { _, hasFocus ->
            input.hint = if (hasFocus) focusedHint else hint
        }
        input.setText(viewModel.searchQuery)
        input.setSelection(input.length())
        updateSearchIcons(!input.text.isNullOrEmpty())
        input.doOnTextChanged { text, _, _, _ ->
            val query = text?.toString().orEmpty()
            updateSearchIcons(query.isNotEmpty())
            viewModel.onQueryChanged(query)
        }
        binding.searchClearIcon.setOnClickListener {
            input.text?.clear()
            hideKeyboard()
        }
        input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard()
                true
            } else {
                false
            }
        }
    }

    private fun updateSearchIcons(hasText: Boolean) {
        binding.searchIcon.isVisible = !hasText
        binding.searchClearIcon.isVisible = hasText
    }

    private fun hideKeyboard() {
        WindowCompat.getInsetsController(requireActivity().window, binding.root)
            .hide(WindowInsetsCompat.Type.ime())
        binding.root.requestFocus()
    }

    private fun render(state: SearchState) {
        binding.recyclerView.isVisible = state is SearchState.Success
        binding.progressBar.isVisible = state == SearchState.Loading
        binding.resultCount.isVisible = state is SearchState.Success || state == SearchState.Empty
        binding.placeholderContainer.isVisible = false
        when (state) {
            SearchState.Idle -> {
                resetPaginationListener()
                showPlaceholder(R.drawable.search_idle)
            }

            SearchState.Pending -> {
                resetPaginationListener()
                vacancyAdapter.clear()
            }

            SearchState.Loading -> {
                resetPaginationListener()
                hideKeyboard()
            }
            is SearchState.Success -> showResults(state)
            SearchState.Empty -> showEmpty()
            is SearchState.Error -> showError(state.reason)
        }
    }

    private fun resetPaginationListener() {
        paginationScrollListener.setLoading(false)
        paginationScrollListener.setLastPage(false)
    }

    private fun showResults(state: SearchState.Success) {
        vacancyAdapter.setData(state.vacancies)
        if (state.isNextPageLoading) {
            vacancyAdapter.showLoadingFooter()
        } else {
            vacancyAdapter.hideLoadingFooter()
        }

        paginationScrollListener.setLoading(state.isNextPageLoading)
        paginationScrollListener.setLastPage(!state.hasNextPage)
        binding.resultCount.text = resources.getQuantityString(R.plurals.search_found_count, state.found, state.found)

        state.nextPageError?.let { reason ->
            Toast.makeText(requireContext(), paginationErrorMessage(reason), Toast.LENGTH_SHORT).show()
            viewModel.onNextPageErrorShow()
        }
    }

    private fun paginationErrorMessage(reason: SearchState.ErrorType): Int = when (reason) {
        SearchState.ErrorType.NO_INTERNET -> R.string.search_no_internet
        SearchState.ErrorType.OTHER -> R.string.search_error
    }

    private fun showEmpty() {
        binding.resultCount.setText(R.string.search_empty_count)
        showPlaceholder(R.drawable.search_empty, R.string.search_empty_message)
    }

    private fun showError(reason: SearchState.ErrorType) {
        when (reason) {
            SearchState.ErrorType.NO_INTERNET -> {
                showPlaceholder(R.drawable.search_no_internet, R.string.search_no_internet)
            }
            SearchState.ErrorType.OTHER -> showPlaceholder(R.drawable.search_server_error, R.string.search_server_error)
        }
    }

    private fun showPlaceholder(image: Int, message: Int? = null) {
        binding.placeholderContainer.isVisible = true
        binding.placeholderImage.setImageResource(image)
        binding.placeholderMessage.isVisible = message != null
        if (message != null) binding.placeholderMessage.setText(message)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshFilterState()
    }

    override fun onDestroyView() {
        binding.recyclerView.removeOnScrollListener(paginationScrollListener)
        binding.recyclerView.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
