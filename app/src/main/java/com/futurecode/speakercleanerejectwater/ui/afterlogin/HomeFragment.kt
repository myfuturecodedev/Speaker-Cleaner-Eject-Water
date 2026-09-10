package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.futurecode.speakercleanerejectwater.BuildConfig
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.ads.interstitial_ad.FullScreenAdsHelper
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.ads.reward.RewardAdsHelper
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentHomeBinding
import com.futurecode.speakercleanerejectwater.notification.NotificationPermissionHelper
import com.futurecode.speakercleanerejectwater.utils.Utils.setAdClickListener
import com.futurecode.speakercleanerejectwater.utils.Utils.showRewardAdDialog

class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {

    private val notificationPermissionHelper = NotificationPermissionHelper(this)
    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper
    private var rewardsHelper: RewardAdsHelper? = null


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nativeAdsHelper = NativeAdsHelper(requireActivity())
        fullScreenAdsHelper = FullScreenAdsHelper(requireActivity())
        rewardsHelper = RewardAdsHelper(requireActivity())


        setupUI()
        setupListeners()
        loadNativeAds()

        val packageName = BuildConfig.APPLICATION_ID

        notificationPermissionHelper.checkAndRequestPermission()

    }

    fun loadNativeAds() {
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
            this@HomeFragment.showRewardAdDialog(onRewardEarned = {

                // Ad khatam hote hi direct instant sound trigger
                findNavController().navigate(R.id.settingsFragment)

            }) {
                Toast.makeText(requireContext(), "Ad failed to display", Toast.LENGTH_SHORT)
                    .show()
            }
        }




        binding.btnStart.setOnClickListener {
            this@HomeFragment.showRewardAdDialog(onRewardEarned = {

                findNavController().navigate(R.id.action_global_to_waterRemovalFragment)

            }) {
                Toast.makeText(requireContext(), "Ad failed to display", Toast.LENGTH_SHORT)
                    .show()
            }
        }



        binding.cvAutoCleaner.setOnClickListener {
            this@HomeFragment.showRewardAdDialog(onRewardEarned = {

                findNavController().navigate(R.id.action_global_to_manualCleanerFragment)

            }) {
                Toast.makeText(requireContext(), "Ad failed to display", Toast.LENGTH_SHORT)
                    .show()
            }
        }


        binding.cvVibrateCleaner.setOnClickListener {
            this@HomeFragment.showRewardAdDialog(onRewardEarned = {

                findNavController().navigate(R.id.action_global_to_vibrateCleanerFragment)

            }) {
                Toast.makeText(requireContext(), "Ad failed to display", Toast.LENGTH_SHORT)
                    .show()
            }
        }



        binding.cvBlower.setOnClickListener {
            this@HomeFragment.showRewardAdDialog(onRewardEarned = {

                findNavController().navigate(R.id.action_global_to_blowerFragment)

            }) {
                Toast.makeText(requireContext(), "Ad failed to display", Toast.LENGTH_SHORT)
                    .show()
            }
        }

    }
}
