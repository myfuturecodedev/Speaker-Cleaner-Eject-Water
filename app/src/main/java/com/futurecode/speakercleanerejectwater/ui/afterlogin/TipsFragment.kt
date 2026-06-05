package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.ads.interstitial_ad.FullScreenAdsHelper
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentTipsBinding
import com.futurecode.speakercleanerejectwater.utils.Utils.setAdClickListener

class TipsFragment : BaseFragment<FragmentTipsBinding>(FragmentTipsBinding::inflate) {

    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initAdsSystem()
        setupListeners()

        // Initialize layout state with the Speaker Tab active by default
        selectTab(true)
    }

    /**
     * Set up and bind ad delivery context models cleanly to our activity framework.
     */
    private fun initAdsSystem() {
        nativeAdsHelper = NativeAdsHelper(requireActivity())
        fullScreenAdsHelper = FullScreenAdsHelper(requireActivity())

        loadAllMiddleNativeAds()
    }

    /**
     * Executes asynchronous ad loads for both middle-nested view placement slots.
     */
    private fun loadAllMiddleNativeAds() {
        // 1. Inflate Ad Unit inside the Speaker Tab Group container layout
        nativeAdsHelper?.showNativeAd(
            nativeBannerAdView = binding.nativeAdsSpeaker.frame,
            mainLayout = binding.nativeAdsSpeaker.mainLayout,
            placeholder = binding.nativeAdsSpeaker.placeholder
        )

        // 2. Inflate Ad Unit inside the Microphone Tab Group container layout
        nativeAdsHelper?.showNativeAd(
            nativeBannerAdView = binding.nativeAdsMicrophone.frame,
            mainLayout = binding.nativeAdsMicrophone.mainLayout,
            placeholder = binding.nativeAdsMicrophone.placeholder
        )
    }

    private fun setupListeners() {
        binding.tabSpeaker.setOnClickListener {
            selectTab(true)
        }

        binding.tabMicrophone.setOnClickListener {
            selectTab(false)
        }

        binding.ivPremium.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            findNavController().navigate(R.id.premiumFragment)
        }

        binding.ivSettings.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            findNavController().navigate(R.id.settingsFragment)
        }
    }

    /**
     * Handles tab switching operations smoothly by adjusting visibility and styling states.
     */
    private fun selectTab(isSpeaker: Boolean) {
        if (isSpeaker) {
            // Update Tab Selector Styles to Active Speaker
            binding.tabSpeaker.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tab_selected)
            binding.ivTabSpeaker.imageTintList = ColorStateList.valueOf(Color.WHITE)
            binding.tvTabSpeaker.setTextColor(Color.WHITE)

            binding.tabMicrophone.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tab_unselected)
            binding.ivTabMicrophone.imageTintList = ColorStateList.valueOf(Color.parseColor("#94A3B8"))
            binding.tvTabMicrophone.setTextColor(Color.parseColor("#94A3B8"))

            // Toggle Content Views (Ad container shifts automatically without structural re-inflation)
            binding.llSpeakerTips.visibility = View.VISIBLE
            binding.llMicrophoneTips.visibility = View.GONE
            binding.tvStepsRecommended.text = getString(R.string._2_steps_recommended)
        } else {
            // Update Tab Selector Styles to Active Microphone
            binding.tabSpeaker.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tab_unselected)
            binding.ivTabSpeaker.imageTintList = ColorStateList.valueOf(Color.parseColor("#94A3B8"))
            binding.tvTabSpeaker.setTextColor(Color.parseColor("#94A3B8"))

            binding.tabMicrophone.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tab_selected)
            binding.ivTabMicrophone.imageTintList = ColorStateList.valueOf(Color.WHITE)
            binding.tvTabMicrophone.setTextColor(Color.WHITE)

            // Toggle Content Views (Ad container shifts automatically without structural re-inflation)
            binding.llSpeakerTips.visibility = View.GONE
            binding.llMicrophoneTips.visibility = View.VISIBLE
            binding.tvStepsRecommended.text = getString(R.string._2_steps_recommended)
        }
    }
}



