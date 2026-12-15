package ru.practicum.android.diploma.ui.favorites

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.practicum.android.diploma.R
import ru.practicum.android.diploma.databinding.FragmentFavoritesBinding
import ru.practicum.android.diploma.domain.models.Vacancy
import ru.practicum.android.diploma.presentation.favorites.FavoritesVacancyState
import ru.practicum.android.diploma.presentation.favorites.FavoritesVacancyViewModel
import ru.practicum.android.diploma.ui.vacancy.VacancyAdapter
import ru.practicum.android.diploma.ui.vacancy.VacancyDetailsFragment

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private val viewModel: FavoritesVacancyViewModel by viewModel()
    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val vacancyAdapter = VacancyAdapter { vacancy ->
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.favoritesFragment) {
            val arguments = Bundle().apply { putString(VacancyDetailsFragment.VACANCY_ID_ARG, vacancy.id) }
            navController.navigate(R.id.action_favoritesFragment_to_vacancyDetailsFragment, arguments)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFavoritesBinding.bind(view)
        vacancyAdapter.stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        binding.rvVacancies.adapter = vacancyAdapter
        binding.retryButton.setOnClickListener { viewModel.retry() }
        observeState()
    }

    private fun observeState() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is FavoritesVacancyState.Loading -> showLoading()
                is FavoritesVacancyState.Content -> showContent(state.vacancies)
                is FavoritesVacancyState.Empty -> showEmpty()
                is FavoritesVacancyState.Error -> showError()
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.isVisible = true
        binding.rvVacancies.isVisible = false
        binding.layoutNoVacancy.isVisible = false
        binding.layoutLoadError.isVisible = false
    }

    private fun showContent(vacancies: List<Vacancy>) {
        binding.progressBar.isVisible = false
        binding.rvVacancies.isVisible = true
        binding.layoutNoVacancy.isVisible = false
        binding.layoutLoadError.isVisible = false

        vacancyAdapter.setData(vacancies)
    }

    private fun showEmpty() {
        binding.progressBar.isVisible = false
        binding.rvVacancies.isVisible = false
        binding.layoutNoVacancy.isVisible = true
        binding.layoutLoadError.isVisible = false

        vacancyAdapter.clear()
    }

    private fun showError() {
        binding.progressBar.isVisible = false
        binding.rvVacancies.isVisible = false
        binding.layoutNoVacancy.isVisible = false
        binding.layoutLoadError.isVisible = true

        vacancyAdapter.clear()
    }

    override fun onDestroyView() {
        binding.rvVacancies.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
