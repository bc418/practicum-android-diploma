package ru.practicum.android.diploma.ui.filter

import android.graphics.Rect
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.view.TouchDelegate
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.practicum.android.diploma.R
import ru.practicum.android.diploma.databinding.FragmentFilterBinding
import ru.practicum.android.diploma.presentation.filter.FilterState
import ru.practicum.android.diploma.presentation.filter.FilterViewModel

class FilterFragment : Fragment(R.layout.fragment_filter) {

    private var _binding: FragmentFilterBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: FilterViewModel by viewModel()
    private var isRendering = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFilterBinding.bind(view)
        binding.root.requestFocus()
        setupInput()
        setupActions()
        viewModel.state.observe(viewLifecycleOwner, ::render)
        viewModel.navigation.observe(viewLifecycleOwner) { navigation ->
            if (navigation != null) handleNavigation(navigation)
        }
    }

    private fun setupInput() {
        binding.salaryContainer.setOnClickListener {
            binding.salaryInput.requestFocus()
            WindowCompat.getInsetsController(requireActivity().window, binding.root)
                .show(WindowInsetsCompat.Type.ime())
        }
        binding.salaryInput.doAfterTextChanged { text ->
            if (!isRendering) viewModel.updateSalary(text?.toString().orEmpty())
        }
        setupSalaryHint()
        binding.salaryInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard()
                true
            } else {
                false
            }
        }
        binding.onlyWithSalaryRow.doOnLayout { row ->
            row.touchDelegate = TouchDelegate(Rect(0, 0, row.width, row.height), binding.onlyWithSalary)
        }
        binding.onlyWithSalary.setOnCheckedChangeListener { _, checked ->
            if (!isRendering) viewModel.updateOnlyWithSalary(checked)
        }
    }

    private fun setupSalaryHint() {
        val input = binding.salaryInput
        val hint = getText(R.string.filter_salary_hint)
        val focusedHint = SpannableString(hint).apply {
            val margin = resources.getDimensionPixelSize(R.dimen.search_cursor_width)
            setSpan(LeadingMarginSpan.Standard(margin), 0, length, Spanned.SPAN_PARAGRAPH)
        }
        input.hint = if (input.hasFocus()) focusedHint else hint
        input.setOnFocusChangeListener { _, hasFocus ->
            input.hint = if (hasFocus) focusedHint else hint
            updateSalaryLabel()
        }
    }

    private fun setupActions() {
        binding.backButton.setOnClickListener { viewModel.onBackPressed() }
        binding.salaryClearButton.setOnClickListener { viewModel.clearSalary() }
        binding.applyButton.setOnClickListener { viewModel.applyFilters() }
        binding.resetButton.setOnClickListener {
            viewModel.reset()
            hideKeyboard()
        }
    }

    private fun render(state: FilterState) {
        isRendering = true
        val input = binding.salaryInput
        if (input.text?.toString() != state.salaryText) {
            val selection = input.selectionStart.coerceAtLeast(0)
            input.setText(state.salaryText)
            input.setSelection(if (input.hasFocus()) selection.coerceAtMost(input.length()) else input.length())
        }
        binding.onlyWithSalary.isChecked = state.onlyWithSalary
        isRendering = false
        binding.salaryClearButton.isVisible = state.hasSalary
        binding.filterActions.isVisible = state.hasActiveFilters
        updateSalaryLabel()
    }

    private fun updateSalaryLabel() {
        val color = when {
            binding.salaryInput.hasFocus() -> R.color.blue
            !binding.salaryInput.text.isNullOrEmpty() -> R.color.black
            else -> R.color.white
        }
        binding.salaryLabel.setTextColor(ContextCompat.getColor(requireContext(), color))
    }

    private fun handleNavigation(navigation: FilterViewModel.Navigation) {
        val navController = findNavController()
        if (navController.currentDestination?.id != R.id.filterFragment) {
            viewModel.onNavigationHandled()
            return
        }
        hideKeyboard()
        if (navigation == FilterViewModel.Navigation.APPLY) {
            navController.previousBackStackEntry?.savedStateHandle?.set(FILTERS_APPLIED, true)
        }
        viewModel.onNavigationHandled()
        navController.popBackStack()
    }

    private fun hideKeyboard() {
        WindowCompat.getInsetsController(requireActivity().window, binding.root)
            .hide(WindowInsetsCompat.Type.ime())
        binding.root.requestFocus()
    }

    override fun onDestroyView() {
        binding.salaryInput.onFocusChangeListener = null
        _binding = null
        super.onDestroyView()
    }

    companion object {
        const val FILTERS_APPLIED = "filters_applied"
    }
}
