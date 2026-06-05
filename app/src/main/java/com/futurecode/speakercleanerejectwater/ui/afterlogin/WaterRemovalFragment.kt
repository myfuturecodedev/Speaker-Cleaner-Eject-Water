package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.content.res.ColorStateList
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.ads.interstitial_ad.FullScreenAdsHelper
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentWaterRemovalBinding
import com.futurecode.speakercleanerejectwater.utils.Utils.setAdClickListener

class WaterRemovalFragment : BaseFragment<FragmentWaterRemovalBinding>(FragmentWaterRemovalBinding::inflate) {

    private var mediaPlayer: MediaPlayer? = null
    private val updateHandler = Handler(Looper.getMainLooper())
    private var circleHeight = 0f

    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper

    private val progressRunnable = object : Runnable {
        override fun run() {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    val currentPos = player.currentPosition.toFloat()
                    val totalDuration = player.duration.toFloat()

                    if (totalDuration > 0) {
                        // Calculate percentage progress strictly based on audio bytes played
                        val progressPercentage = ((currentPos / totalDuration) * 100).toInt().coerceIn(0, 100)

                        // Update Progress Percentage Text
                        binding.tvProgressPercent.text = progressPercentage.toString()

                        // Update Wave Level translation safely matching calculated dynamic progress
                        val translationY = circleHeight * (1 - (progressPercentage / 100f))
                        binding.viewWave.translationY = translationY
                    }

                    // Poll playback every 100ms for completely fluid layout transitions
                    updateHandler.postDelayed(this, 100)
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nativeAdsHelper= NativeAdsHelper(requireActivity())
        fullScreenAdsHelper= FullScreenAdsHelper(requireActivity())


        // Cache baseline dimension properties once view layout calculation passes finish
        circleHeight = resources.getDimension(com.intuit.sdp.R.dimen._190sdp)

        setupListeners()
        startCleaningProcess()

        loadNativeAds()
    }

    private fun setupListeners() {
        // Back Button
        binding.btnBack.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            stopCleaningProcess()
            findNavController().navigateUp()
        }

        // Stop Cleaning Button
        binding.btnStop.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            stopCleaningProcess()
            findNavController().navigateUp()
        }

    }

    private fun startCleaningProcess() {
        binding.btnStop.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.red_stop))

        try {
            // Create and initialize your cleaning frequency audio asset
            // Place your audio file (e.g., cleaner_sound.mp3) inside res/raw/ folder
            mediaPlayer = MediaPlayer.create(requireContext(), R.raw.water_remover).apply {
                isLooping = false // Ensures it runs exactly once up to 100% boundary

                setOnCompletionListener {
                    onProcessComplete()
                }

                start()
            }

            // Fire off your UI updates tracking loop synchronously with audio ignition
            updateHandler.post(progressRunnable)

        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback safety to prevent app hanging if audio resource fails to load
            findNavController().navigateUp()
        }
    }

    private fun stopCleaningProcess() {
        // Stop UI polling loop instantly
        binding.btnStop.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.primary_blue))

        updateHandler.removeCallbacks(progressRunnable)

        // Terminate and release media player memory resource pipelines safely
        mediaPlayer?.let { player ->
            if (player.isPlaying) {
                player.stop()
            }
            player.release()
        }
        mediaPlayer = null
    }


    fun loadNativeAds(){
        nativeAdsHelper = NativeAdsHelper(requireActivity())
        nativeAdsHelper?.showNativeAd(
            nativeBannerAdView = binding.nativeAds3.frame,
            mainLayout = binding.nativeAds3.mainLayout,
            placeholder = binding.nativeAds3.placeholder
        )
    }

    private fun onProcessComplete() {
        stopCleaningProcess()
        // Clean up UI to final crisp state explicitly
        binding.tvProgressPercent.text = "100"
        binding.viewWave.translationY = 0f
    }

    override fun onDestroyView() {
        stopCleaningProcess()
        super.onDestroyView()
    }
}