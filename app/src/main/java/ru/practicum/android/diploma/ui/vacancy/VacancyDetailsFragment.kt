package ru.practicum.android.diploma.ui.vacancy

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ru.practicum.android.diploma.R
import ru.practicum.android.diploma.databinding.FragmentVacancyDetailsBinding

class VacancyDetailsFragment : Fragment(R.layout.fragment_vacancy_details) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentVacancyDetailsBinding.bind(view)
        binding.backButton.setOnClickListener { findNavController().navigateUp() }
    }
}
