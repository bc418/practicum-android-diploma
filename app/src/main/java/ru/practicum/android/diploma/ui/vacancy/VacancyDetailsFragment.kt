package ru.practicum.android.diploma.ui.vacancy

import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.practicum.android.diploma.R
import ru.practicum.android.diploma.databinding.FragmentVacancyDetailsBinding
import ru.practicum.android.diploma.domain.models.VacancyContacts
import ru.practicum.android.diploma.domain.models.VacancyDetails
import ru.practicum.android.diploma.presentation.vacancy.FavoriteButtonState
import ru.practicum.android.diploma.presentation.vacancy.VacancyDetailsState
import ru.practicum.android.diploma.presentation.vacancy.VacancyDetailsViewModel
import ru.practicum.android.diploma.util.HtmlUtils
import ru.practicum.android.diploma.util.SalaryFormatter
import ru.practicum.android.diploma.util.image.loadVacancyLogo

class VacancyDetailsFragment : Fragment(R.layout.fragment_vacancy_details) {

    private val vacancyId: String by lazy {
        requireArguments().getString(VACANCY_ID_ARG) ?: ""
    }

    private val viewModel: VacancyDetailsViewModel by viewModel()
    private var _binding: FragmentVacancyDetailsBinding? = null
    private val binding get() = requireNotNull(_binding)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentVacancyDetailsBinding.bind(view)
        setupToolbar()
        observeState()
        observeFavorite()

        viewModel.loadVacancyDetails(vacancyId)
    }

    private fun setupToolbar() {
        binding.backButton.setOnClickListener { findNavController().navigateUp() }
        binding.shareButton.setOnClickListener { shareVacancy() }
        binding.favoriteButton.setOnClickListener { viewModel.toggleFavorite() }
    }

    private fun observeState() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is VacancyDetailsState.Idle -> {}
                is VacancyDetailsState.Loading -> showLoading()
                is VacancyDetailsState.Success -> showDetails(state.details, state.isOffline)
                is VacancyDetailsState.Error -> showError(state.reason)
            }
            renderFavorite(viewModel.favoriteState.value ?: FavoriteButtonState())
        }
    }

    private fun observeFavorite() {
        viewModel.favoriteState.observe(viewLifecycleOwner, ::renderFavorite)
        viewModel.favoriteError.observe(viewLifecycleOwner) { hasError ->
            if (hasError) {
                Toast.makeText(requireContext(), R.string.search_error, Toast.LENGTH_SHORT).show()
                viewModel.onFavoriteErrorShown()
            }
        }
    }

    private fun renderFavorite(state: FavoriteButtonState) {
        val hasDetails = viewModel.state.value is VacancyDetailsState.Success
        val isFavorite = state.isFavorite == true
        binding.favoriteButton.isVisible = hasDetails
        binding.favoriteButton.isEnabled = hasDetails && !state.isUpdating
        binding.favoriteButton.setImageResource(
            if (isFavorite) R.drawable.ic_details_favorite_on else R.drawable.ic_details_favorite_off
        )
        val description = when (state.isFavorite) {
            true -> R.string.details_favorite_remove
            false -> R.string.details_favorite_add
            null -> R.string.details_favorite_retry
        }
        binding.favoriteButton.contentDescription = getString(description)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshFavoriteStatus()
    }

    private fun showLoading() {
        binding.shareButton.isVisible = false
        binding.progressBar.isVisible = true
        binding.detailsContent.isVisible = false
        binding.placeholderContainer.isVisible = false
    }

    private fun showDetails(details: VacancyDetails, isOffline: Boolean) {
        binding.progressBar.isVisible = false
        binding.detailsContent.isVisible = true
        binding.placeholderContainer.isVisible = false

        binding.vacancyName.text = details.name.orEmpty()

        val salaryText = SalaryFormatter.format(requireContext(), details.salary)
        binding.vacancySalary.text = salaryText
        binding.vacancySalary.isVisible = salaryText.isNotEmpty()

        bindEmployer(details, isOffline)
        bindTextSection(binding.vacancyExperience, binding.experienceContainer, details.experience.orEmpty())

        val conditions = buildConditions(details)
        binding.vacancyWorkConditions.text = conditions
        binding.vacancyWorkConditions.isVisible = conditions.isNotEmpty()
        binding.workInfoContainer.isVisible = !details.experience.isNullOrEmpty() || conditions.isNotEmpty()
        bindTextSection(binding.vacancySkills, binding.skillsContainer, details.skills.joinToString("\n") { "• $it" })
        bindDescription(details)
        bindContacts(details)

        binding.shareButton.isVisible = !details.url.isNullOrEmpty()
    }

    private fun bindTextSection(textView: TextView, container: View, value: String) {
        textView.text = value
        container.isVisible = value.isNotEmpty()
    }

    private fun bindEmployer(details: VacancyDetails, isOffline: Boolean) {
        val employer = details.employer ?: run {
            binding.employerContainer.isVisible = false
            return
        }
        binding.employerName.text = employer.name.orEmpty()
        binding.employerLocation.text = details.areaName.orEmpty()
        binding.employerContainer.isVisible = true
        binding.employerLogo.loadVacancyLogo(employer.logoUrl.takeUnless { isOffline })
    }

    private fun bindDescription(details: VacancyDetails) {
        val raw = details.description.orEmpty()
        if (raw.isEmpty()) {
            binding.descriptionContainer.isVisible = false
            return
        }

        val parsed = Html.fromHtml(raw.replace(HEADING_REGEX, ""), Html.FROM_HTML_MODE_COMPACT)
        binding.vacancyDescription.text = HtmlUtils.widenBulletGap(parsed, resources.displayMetrics.density)
        binding.descriptionContainer.isVisible = true
    }

    private fun buildConditions(details: VacancyDetails): String =
        listOfNotNull(details.schedule, details.employment).joinToString(", ")

    private fun showError(errorType: VacancyDetailsState.ErrorType) {
        binding.shareButton.isVisible = false
        binding.progressBar.isVisible = false
        binding.detailsContent.isVisible = false
        binding.placeholderContainer.isVisible = true

        val (imageRes, textRes) = when (errorType) {
            VacancyDetailsState.ErrorType.NO_INTERNET ->
                R.drawable.search_no_internet to R.string.search_no_internet

            VacancyDetailsState.ErrorType.NOT_FOUND ->
                R.drawable.details_not_found to R.string.details_not_found

            VacancyDetailsState.ErrorType.OTHER ->
                R.drawable.details_server_error to R.string.search_server_error
        }

        binding.placeholderImage.setImageResource(imageRes)
        binding.placeholderMessage.setText(textRes)
    }

    private fun bindContacts(details: VacancyDetails) {
        val contacts = details.contacts
        binding.contactsContainer.isVisible = contacts != null
        if (contacts == null) return

        bindContactNameAndEmail(contacts)
        bindPhones(contacts)
    }

    private fun bindContactNameAndEmail(contacts: VacancyContacts) {
        val name = contacts.name.orEmpty()
        binding.contactName.text = name
        binding.contactName.isVisible = name.isNotEmpty()

        val email = contacts.email.orEmpty()
        binding.contactEmail.text = email
        binding.contactEmail.isVisible = email.isNotEmpty()
        binding.contactEmail.setOnClickListener {
            if (email.isNotEmpty()) {
                startActivity(
                    Intent(Intent.ACTION_SENDTO).apply { data = "mailto:$email".toUri() }
                )
            }
        }
    }

    private fun bindPhones(contacts: VacancyContacts) {
        binding.contactPhones.removeAllViews()

        contacts.phones.forEach { phone ->
            val phoneView = layoutInflater.inflate(
                R.layout.item_details_phone,
                binding.contactPhones,
                false
            ) as LinearLayout

            val numberText = phoneView.findViewById<TextView>(R.id.phoneNumber)
            val commentText = phoneView.findViewById<TextView>(R.id.phoneComment)

            numberText.text = phone.formatted.orEmpty()
            numberText.setOnClickListener {
                phone.formatted?.let { formatted ->
                    startActivity(
                        Intent(Intent.ACTION_DIAL).apply { data = "tel:$formatted".toUri() }
                    )
                }
            }

            val comment = phone.comment.orEmpty()
            commentText.text = comment
            commentText.isVisible = comment.isNotEmpty()

            binding.contactPhones.addView(phoneView)
        }
    }

    private fun shareVacancy() {
        val state = viewModel.state.value
        if (state is VacancyDetailsState.Success) {
            val details = state.details
            val shareText = "${details.name}\n${details.url}"

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(intent, getString(R.string.details_share)))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val VACANCY_ID_ARG = "vacancyId"
        private val HEADING_REGEX = Regex("^\\s*<h[12]>.*?</h[12]>", RegexOption.IGNORE_CASE)
    }
}
