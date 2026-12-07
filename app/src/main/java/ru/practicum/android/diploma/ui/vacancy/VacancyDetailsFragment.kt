package ru.practicum.android.diploma.ui.vacancy

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import ru.practicum.android.diploma.R
import ru.practicum.android.diploma.databinding.FragmentVacancyDetailsBinding

class VacancyDetailsFragment : Fragment(R.layout.fragment_vacancy_details) {

    private val vacancyId: String by lazy {
        requireArguments().getString("vacancyId") ?: ""
    }
    private var _binding: FragmentVacancyDetailsBinding? = null
    private val binding get() = requireNotNull(_binding)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentVacancyDetailsBinding.bind(view)

        binding.tvVacancyId.text = "ID вакансии: $vacancyId"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
