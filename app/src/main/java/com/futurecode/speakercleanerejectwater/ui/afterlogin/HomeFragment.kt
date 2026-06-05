package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.SeekBar
import androidx.navigation.fragment.findNavController
import com.futurecode.speakercleanerejectwater.BuildConfig
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.ads.interstitial_ad.FullScreenAdsHelper
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentHomeBinding
import com.futurecode.speakercleanerejectwater.notification.NotificationPermissionHelper
import com.futurecode.speakercleanerejectwater.utils.Utils.setAdClickListener

class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {

    private val notificationPermissionHelper = NotificationPermissionHelper(this)
    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nativeAdsHelper= NativeAdsHelper(requireActivity())
        fullScreenAdsHelper= FullScreenAdsHelper(requireActivity())


        setupUI()
        setupListeners()
        loadNativeAds()

        val packageName = BuildConfig.APPLICATION_ID
        Log.d("TAG", "onViewCreated: ${prefManager.selectedLanguage}")
        Log.d("TAG", "onViewCreated: ${packageName}")

        notificationPermissionHelper.checkAndRequestPermission()

    }

    fun loadNativeAds(){
        nativeAdsHelper = NativeAdsHelper(requireActivity())
        nativeAdsHelper?.showNativeAd(
            nativeBannerAdView = binding.nativeAds3.frame,
            mainLayout = binding.nativeAds3.mainLayout,
            placeholder = binding.nativeAds3.placeholder
        )
    }

    private fun setupUI() {
        // Synchronize Volume text with SeekBar progress
        binding.tvVolumePercent.text = "${binding.sbVolume.progress}%"

        // Show Native Ads if container exists
        //showAds(binding.flNativeAd)
    }

    private fun setupListeners() {
        // Volume SeekBar Change
        binding.sbVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvVolumePercent.text = "$progress%"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Header Navigation
        binding.ivPremium.setOnClickListener {
            findNavController().navigate(R.id.premiumFragment)
        }

        binding.ivSettings.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            findNavController().navigate(R.id.settingsFragment)
        }


        // Mode Card Click Listeners
        binding.btnStart.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            findNavController().navigate(R.id.action_global_to_waterRemovalFragment)
        }

        // Mode Card Click Listeners
        binding.cvAutoCleaner.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            // Auto cleaning
            findNavController().navigate(R.id.action_global_to_manualCleanerFragment)
        }

        binding.cvVibrateCleaner.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            // Vibrate cleaning logic
              findNavController().navigate(R.id.action_global_to_vibrateCleanerFragment)

        }

        binding.cvBlower.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            // Blower logic
            findNavController().navigate(R.id.action_global_to_blowerFragment)
        }
    }
}
