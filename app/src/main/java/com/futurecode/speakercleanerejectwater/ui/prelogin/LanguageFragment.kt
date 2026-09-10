package com.futurecode.speakercleanerejectwater.ui.prelogin

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.activity.MainActivity
import com.futurecode.speakercleanerejectwater.activity.MyApplication
import com.futurecode.speakercleanerejectwater.adapter.LanguageAdapter
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentLanguageBinding
import com.futurecode.speakercleanerejectwater.viewModel.LanguageViewModel


class LanguageFragment : BaseFragment<FragmentLanguageBinding>(FragmentLanguageBinding::inflate) {

    private val viewModel: LanguageViewModel by viewModels()
    private lateinit var languageAdapter: LanguageAdapter
    private var from = ""


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        from = arguments?.getString("from") ?: ""

        setupRecyclerView()
        setupSearchPipeline()
        observeViewModelData()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        languageAdapter = LanguageAdapter(requireActivity()) { selectedLanguage ->
            // Update selected language state inside the adapter if required
            viewModel.selectLanguage(selectedLanguage)
        }

        binding.rvLanguageList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = languageAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupSearchPipeline() {
        binding.etSearchLanguage.doAfterTextChanged { text ->
            viewModel.filterLanguages(text?.toString() ?: "")
        }
    }

    private fun observeViewModelData() {
        viewModel.uiLanguageList.observe(viewLifecycleOwner) { rawLanguages ->
            val mixedListWithAds = mutableListOf<Any>()

            rawLanguages.forEachIndexed { index, languageModel ->
                mixedListWithAds.add(languageModel)
                if (index == 2) {
                    mixedListWithAds.add("AD_UNIT")
                }
            }
            languageAdapter.submitList(mixedListWithAds)
        }

        binding.btnConfirmSelection.isEnabled = false
        viewModel.selectedLanguage.observe(viewLifecycleOwner) { selected ->
            binding.btnConfirmSelection.isEnabled = (selected != null)
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.btnConfirmSelection.setOnClickListener {
            val confirmedLanguage = viewModel.selectedLanguage.value
            confirmedLanguage?.let {
                // 1. Save preferences natively
                prefManager.selectedLanguage = it.languageCode
                prefManager.isLanguageSelectedFirstTime = true

                // 2. Refresh application configuration locale context strings
                MyApplication.setLocale(requireContext())

//                // 3. Force completely clean restart target to apply language mutations globally
//                val intent = Intent(requireActivity(), MainActivity::class.java)
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                startActivity(intent)
//
//                // Kill current hosting activity container cleanly
//                requireActivity().finish()


                if (from == SOURCE_AUTH) {
                    findNavController().navigate(R.id.action_languageFragment_to_onBoardingFragment)
                } else {
                    findNavController().navigateUp()
                }
            }
        }
    }

    private companion object {
        const val SOURCE_AUTH = "auth"
    }
}