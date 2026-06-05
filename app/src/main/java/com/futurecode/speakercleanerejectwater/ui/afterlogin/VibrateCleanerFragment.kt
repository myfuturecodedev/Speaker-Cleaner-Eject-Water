package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.animation.ValueAnimator
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentVibrateCleanerBinding
import android.media.MediaPlayer
import com.futurecode.speakercleanerejectwater.ads.interstitial_ad.FullScreenAdsHelper
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.utils.Utils.setAdClickListener
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log


class VibrateCleanerFragment : BaseFragment<FragmentVibrateCleanerBinding>(FragmentVibrateCleanerBinding::inflate) {

    private var isCleaning = false
    private var isStrongSelected = true
    private var progressAnimator: ValueAnimator? = null
    private val cleaningDuration = 30000L // 30 seconds
    private var mediaPlayer: MediaPlayer? = null

    // Hardware Vibration instance pointer
    private var vibrator: Vibrator? = null

    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nativeAdsHelper = NativeAdsHelper(requireActivity())
        fullScreenAdsHelper = FullScreenAdsHelper(requireActivity())

        // Initialize the version-managed hardware vibrator service subsystem safely
        initVibratorService()

        setupUI()
        setupListeners()
        loadNativeAds()
    }

    private fun initVibratorService() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = requireContext().getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    private fun setupUI() {
        updateTabUI()
        binding.tvProgressPercent.text = "0"
        setFormattedDescription()
        binding.tvSafeHint.visibility = View.INVISIBLE
    }

    private fun setFormattedDescription() {
        val line1 = getString(R.string.vibrating_high_frequency)
        val line2 = getString(R.string.eject_dust_moisture)
        val fullText = "$line1\n$line2"

        val spannable = SpannableStringBuilder(fullText)
        val startIndex = fullText.indexOf(line2)
        if (startIndex != -1) {
            spannable.setSpan(
                StyleSpan(Typeface.BOLD),
                startIndex,
                startIndex + line2.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        binding.tvDescription.text = spannable
    }

    private fun setupListeners() {
        binding.btnBack.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            stopCleaning(isViewAvailable = false)
            findNavController().navigateUp()
        }

        binding.tabNormal.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            if (isStrongSelected) {
                isStrongSelected = false
                updateTabUI()
                if (isCleaning) {
                    updateHardwareVibrationAndAudio()
                }
            }
        }

        binding.tabStrong.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            if (!isStrongSelected) {
                isStrongSelected = true
                updateTabUI()
                if (isCleaning) {
                    updateHardwareVibrationAndAudio()
                }
            }
        }

        binding.btnAction.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            val currentProgress = binding.tvProgressPercent.text.toString().toIntOrNull() ?: 0
            if (currentProgress == 100) {
                binding.tvProgressPercent.text = "0"
            }

            if (isCleaning) {
                stopCleaning(isViewAvailable = true)
            } else {
                startCleaning()
            }
        }
    }

    private fun startCleaning() {
        isCleaning = true
        binding.btnAction.text = getString(R.string.stop_cleaning)
        binding.btnAction.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.red_stop))
        binding.btnAction.setIconResource(R.drawable.ic_stop)
        binding.tvSafeHint.visibility = View.VISIBLE

        val currentProgress = binding.tvProgressPercent.text.toString().toIntOrNull() ?: 0
        progressAnimator = ValueAnimator.ofInt(currentProgress, 100).apply {
            duration = cleaningDuration * (100 - currentProgress) / 100
            interpolator = LinearInterpolator()
            addUpdateListener { animator ->
                val progress = animator.animatedValue as Int
                binding.tvProgressPercent.text = progress.toString()

                if (progress == 100) {
                    onCleaningComplete()
                }
            }
            start()
        }

        updateHardwareVibrationAndAudio()
    }

    private fun stopCleaning(isViewAvailable: Boolean = true) {
        isCleaning = false
        progressAnimator?.cancel()
        releaseMediaPlayer()

        // FIXED: Kill continuous haptic vibration sequence immediately
        vibrator?.cancel()

        if (!isViewAvailable || view == null) return

        val currentProgress = binding.tvProgressPercent.text.toString().toIntOrNull() ?: 0

        if (currentProgress == 100) {
            findNavController().navigate(R.id.action_vibrateCleanerFragment_to_testSpeakerFragment)
        } else {
            binding.btnAction.text = getString(R.string.start_cleaning)
            binding.btnAction.setIconResource(R.drawable.ic_play_arrow)
        }

        binding.btnAction.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.primary_blue))
        binding.tvSafeHint.visibility = View.INVISIBLE
    }

    private fun onCleaningComplete() {
        stopCleaning(isViewAvailable = true)
    }

    private fun updateHardwareVibrationAndAudio() {
        // 1. Manage Audio Frequency playback rules
        releaseMediaPlayer()
        val audioResId = if (isStrongSelected) R.raw.vibrate_strong else R.raw.vibtae_normal
        try {
            mediaPlayer = MediaPlayer.create(requireContext(), audioResId).apply {
                isLooping = true
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Manage Physical Hardware Vibration output version-wise
        vibrator?.cancel() // Stop any running vibration before changing frequency patterns

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Modern API 26+ Amplitude control settings
            // Strong mode sets 255 (Max intensity), Normal mode sets 120 (Medium structural intensity)
            val amplitude = if (isStrongSelected) VibrationEffect.DEFAULT_AMPLITUDE else 120

            // Generate a repeating pattern to simulate heavy haptic oscillations
            val timings = longArrayOf(0, 400, 200, 400)
            val amplitudes = intArrayOf(0, amplitude, 0, amplitude)

            val effect = VibrationEffect.createWaveform(timings, amplitudes, 0) // '0' means loop forever
            vibrator?.vibrate(effect)
        } else {
            // Legacy Fallback for Android 7 (API 24/25)
            // We control intensity using alternating intervals (shorter pauses make it feel stronger)
            val pattern = if (isStrongSelected) {
                longArrayOf(0, 500, 50, 500) // Strong mode: Continuous buzz loops
            } else {
                longArrayOf(0, 200, 400, 200) // Normal mode: Intermittent pulsed haptics
            }
            @Suppress("DEPRECATION")
            vibrator?.vibrate(pattern, 0) // '0' means loop forever
        }
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        mediaPlayer = null
    }

    private fun updateTabUI() {
        val white = ContextCompat.getColor(requireContext(), R.color.white)
        val inactiveText = ContextCompat.getColor(requireContext(), R.color.bnv_inactive)
        val activeBg = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tab_selected)
        val inactiveBg = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tab_unselected)

        if (isStrongSelected) {
            binding.tabStrong.background = activeBg
            binding.tvTabStrong.setTextColor(white)
            binding.ivTabStrong.imageTintList = ColorStateList.valueOf(white)

            binding.tabNormal.background = inactiveBg
            binding.tvTabNormal.setTextColor(inactiveText)
            binding.ivTabNormal.imageTintList = ColorStateList.valueOf(inactiveText)
        } else {
            binding.tabStrong.background = inactiveBg
            binding.tvTabStrong.setTextColor(inactiveText)
            binding.ivTabStrong.imageTintList = ColorStateList.valueOf(inactiveText)

            binding.tabNormal.background = activeBg
            binding.tvTabNormal.setTextColor(white)
            binding.ivTabNormal.imageTintList = ColorStateList.valueOf(white)
        }
    }

    fun loadNativeAds(){
        nativeAdsHelper = NativeAdsHelper(requireActivity())
        nativeAdsHelper.showNativeAd(
            nativeBannerAdView = binding.nativeAds3.frame,
            mainLayout = binding.nativeAds3.mainLayout,
            placeholder = binding.nativeAds3.placeholder
        )
    }

    override fun onDestroyView() {
        stopCleaning(isViewAvailable = false)
        super.onDestroyView()
    }
}




