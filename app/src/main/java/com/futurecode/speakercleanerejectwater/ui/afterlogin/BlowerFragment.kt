package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.findNavController
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentBlowerBinding
import com.airbnb.lottie.LottieDrawable
import android.animation.ValueAnimator

import android.view.animation.AccelerateDecelerateInterpolator
import androidx.constraintlayout.widget.ConstraintLayout
import com.futurecode.speakercleanerejectwater.ads.interstitial_ad.FullScreenAdsHelper
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.utils.Utils.setAdClickListener

import android.content.res.ColorStateList
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.core.content.ContextCompat


class BlowerFragment : BaseFragment<FragmentBlowerBinding>(FragmentBlowerBinding::inflate) {

    private var isBlowing = false
    private var currentIntensity = 50 // 0-100 scale

    private var biasAnimator: ValueAnimator? = null
    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper

    // Hardware Audio Media Player Pointer instance
    private var mediaPlayer: MediaPlayer? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nativeAdsHelper = NativeAdsHelper(requireActivity())
        fullScreenAdsHelper = FullScreenAdsHelper(requireActivity())

        setupUI()
        setupListeners()
        loadNativeAds()
    }

    private fun setupUI() {
        updateIntensityUI(50, animate = false)
        binding.tvSafeHint.visibility = View.INVISIBLE
        binding.ivFan.repeatCount = LottieDrawable.INFINITE
    }

    private fun setupListeners() {
        binding.btnBack.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            stopBlowing()
            findNavController().navigateUp()
        }

        binding.btnLow.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            updateIntensityUI(20, animate = true)
        }

        binding.btnBoost.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            updateIntensityUI(100, animate = true)
        }

        binding.btnAction.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            if (isBlowing) {
                stopBlowing()
            } else {
                startBlowing()
            }
        }
    }

    private fun startBlowing() {
        isBlowing = true
        binding.tvSafeHint.visibility = View.VISIBLE

        // Update action button state styling to indicate a running state
        //binding.btnAction.text = getString(R.string.stop_cleaning)
        binding.btnAction.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.red_stop))

        updateIntensityUI(50, animate = true)

        updateLottieAnimationSpeed()
        binding.ivFan.playAnimation()

        // ✅ PLAY BLOWER SOUND LOOP
        startBlowerAudioLoop()
    }

    private fun stopBlowing() {
        isBlowing = false
        binding.ivFan.pauseAnimation()
        binding.tvSafeHint.visibility = View.INVISIBLE

        // Reset action button state back to default initialization theme colors
       // binding.btnAction.text = getString(R.string.start_cleaning)
        binding.btnAction.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.primary_blue))

        updateIntensityUI(0, animate = true)

        // ✅ STOP BLOWER SOUND LOOP Cleanly
        releaseMediaPlayer()
    }

    private fun startBlowerAudioLoop() {
        releaseMediaPlayer()
        try {
            mediaPlayer = MediaPlayer.create(requireContext(), R.raw.blow_sound).apply {
                isLooping = true

                // FORCE HARDWARE TO TREAT THIS AS A HIGH-VOLUME SYSTEM UTILITY
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY) // Bypasses standard soft media limits
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )

                start()
            }
            updateAudioVolumeScaling()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateAudioVolumeScaling() {
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    // OLD: val volumeFactor = 0.3f + (currentIntensity / 100f) * 0.7f

                    // FIXED: Boost baseline volume and scale to 1.0f (absolute max structural gain)
                    val volumeFactor = 0.6f + (currentIntensity / 100f) * 0.4f

                    // Coerce the values between 0.0f and 1.0f just to prevent any boundary clipping errors
                    val safeVolume = volumeFactor.coerceIn(0.0f, 1.0f)
                    player.setVolume(safeVolume, safeVolume)

                    // Manage audio pitch acceleration cleanly
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                        val playbackParams = player.playbackParams

                        // Keep the pitch curve a bit closer to 1.0x so it doesn't thin out the bass frequencies
                        playbackParams.speed = 0.9f + (currentIntensity / 100f) * 0.3f
                        player.playbackParams = playbackParams
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaPlayer = null
        }
    }

    fun loadNativeAds() {
        nativeAdsHelper = NativeAdsHelper(requireActivity())
        nativeAdsHelper.showNativeAd(
            nativeBannerAdView = binding.nativeAds3.frame,
            mainLayout = binding.nativeAds3.mainLayout,
            placeholder = binding.nativeAds3.placeholder
        )
    }

    private fun updateIntensityUI(newIntensity: Int, animate: Boolean = false) {
        this.currentIntensity = newIntensity

        binding.tvCurrentIntensity.text = when {
            newIntensity < 40 -> getString(R.string.low)
            newIntensity <= 70 -> getString(R.string.medium)
            else -> getString(R.string.high)
        }

        val targetBias = newIntensity / 100f
        val params = binding.viewThumb.layoutParams as ConstraintLayout.LayoutParams
        val currentBias = params.horizontalBias

        biasAnimator?.cancel()

        if (animate) {
            biasAnimator = ValueAnimator.ofFloat(currentBias, targetBias).apply {
                duration = 450L
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener { animator ->
                    val animatedBias = animator.animatedValue as Float
                    val layoutParams = binding.viewThumb.layoutParams as ConstraintLayout.LayoutParams
                    layoutParams.horizontalBias = animatedBias
                    binding.viewThumb.layoutParams = layoutParams
                }
                start()
            }
        } else {
            params.horizontalBias = targetBias
            binding.viewThumb.layoutParams = params
        }

        if (isBlowing) {
            updateLottieAnimationSpeed()
            // ✅ Dynamically scale audio frequency curves on thumb tracking motions
            updateAudioVolumeScaling()
        }
    }

    private fun updateLottieAnimationSpeed() {
        val calculationIntensity = if (currentIntensity == 0) 20 else currentIntensity
        val speedMultiplier = 0.5f + (calculationIntensity / 100f) * 2.5f
        binding.ivFan.speed = speedMultiplier
    }

    override fun onDestroyView() {
        biasAnimator?.cancel()
        // Always kill native hardware sound loops when the screen fragments clear from device memory memory
        releaseMediaPlayer()
        super.onDestroyView()
    }
}