package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.net.toUri
import androidx.navigation.fragment.findNavController
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.ads.interstitial_ad.FullScreenAdsHelper
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentSettingsBinding
import com.futurecode.speakercleanerejectwater.utils.Utils.setAdClickListener
import java.util.Locale

class SettingsFragment : BaseFragment<FragmentSettingsBinding>(FragmentSettingsBinding::inflate) {

    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nativeAdsHelper= NativeAdsHelper(requireActivity())
        fullScreenAdsHelper= FullScreenAdsHelper(requireActivity())

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        // Display current language name
        val currentLangCode = prefManager.selectedLanguage
        val locale = Locale.forLanguageTag(currentLangCode)
        binding.tvSelectedLang.text = locale.getDisplayLanguage(locale).replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
    }

    private fun setupListeners() {
        // Back Button
        binding.btnBack.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            findNavController().navigateUp()
        }

        // --- GENERAL Section ---

        binding.rowLanguage.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            // Navigate to Language selection flow if needed
             findNavController().navigate(R.id.action_global_to_languageFragment)
        }

        binding.rowRate.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=${requireContext().packageName}".toUri()))
            } catch (e: Exception) {
                startActivity(Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=${requireContext().packageName}".toUri()))
            }
        }

        binding.rowShare.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
                putExtra(Intent.EXTRA_TEXT, "Check out Speaker Cleaner app: https://play.google.com/store/apps/details?id=${requireContext().packageName}")
            }
            startActivity(Intent.createChooser(shareIntent, "Share via"))
        }

        binding.rowFeedback.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = "mailto:".toUri()
                putExtra(Intent.EXTRA_EMAIL, arrayOf("support@futurecode.io"))
                putExtra(Intent.EXTRA_SUBJECT, "Feedback for Speaker Cleaner")
            }
            try {
                startActivity(Intent.createChooser(emailIntent, "Send Feedback"))
            } catch (e: Exception) {
                // Handle case where no email app is installed
            }
        }

        // --- PREMIUM Promo ---

        binding.btnUpgradeNow.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            findNavController().navigate(R.id.premiumFragment)
        }

        if (!prefManager.isUserHasPremium){
            binding.btnClosePremium.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
                binding.cardPremium.visibility= View.GONE
            }
            binding.cardPremium.visibility= View.GONE

        }else{
            binding.cardPremium.visibility= View.VISIBLE

        }

        // --- MORE Section ---

        binding.rowPrivacy.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(prefManager.privacyPolicy ?: "")) // Replace with actual URL
            startActivity(browserIntent)
        }

        binding.rowUpdate.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=${requireContext().packageName}".toUri()))
            } catch (e: Exception) {
                startActivity(Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=${requireContext().packageName}".toUri()))
            }
        }

        binding.rowSubscription.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            findNavController().navigate(R.id.premiumFragment)
        }

        binding.rowRestore.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            // Restore purchase logic would go here
        }
    }
}
