package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.RotateAnimation
import android.widget.SeekBar
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.ads.interstitial_ad.FullScreenAdsHelper
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentTestSpeakerBinding
import com.futurecode.speakercleanerejectwater.utils.Utils.setAdClickListener

class TestSpeakerFragment : BaseFragment<FragmentTestSpeakerBinding>(FragmentTestSpeakerBinding::inflate) {

    private var mediaPlayer: MediaPlayer? = null
    private var rotateAnimation: RotateAnimation? = null
    private var isPlaying = false

    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nativeAdsHelper= NativeAdsHelper(requireActivity())
        fullScreenAdsHelper= FullScreenAdsHelper(requireActivity())


        setupToolbar()
        setupVolumeControl()
        setupAudioPlayback()
        loadNativeAds()
    }

    private fun setupToolbar() {
        binding.btnBack.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            // Adjust navigation pattern to match your project setup (e.g., findNavController().navigateUp())
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
    }

    private fun setupVolumeControl() {
        // Initialize volume percentage text badge matching the layout default state (80)
        binding.tvPercentBadge.text = "80%"

        binding.sbVolumeBoost.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvPercentBadge.text = "$progress%"

                // Adjust audio track playback volume output dynamically on the fly
                if (mediaPlayer != null) {
                    val volumeValue = progress / 100f
                    mediaPlayer?.setVolume(volumeValue, volumeValue)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    fun loadNativeAds(){
        nativeAdsHelper = NativeAdsHelper(requireActivity())
        nativeAdsHelper?.showNativeAd(
            nativeBannerAdView = binding.nativeAds3.frame,
            mainLayout = binding.nativeAds3.mainLayout,
            placeholder = binding.nativeAds3.placeholder
        )
    }
    private fun setupAudioPlayback() {
        binding.imgPlay.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            if (isPlaying) {
                pauseSound()
            } else {
                playSound()
            }
        }
    }

    private fun playSound() {
        if (mediaPlayer == null) {
            // Replace R.raw.test_sound with your actual raw test audio file resource name
            mediaPlayer = MediaPlayer.create(requireContext(), R.raw.water_remover).apply {
                isLooping = true

                // Set initial audio output matched to current SeekBar progress position
                val currentVolume = binding.sbVolumeBoost.progress / 100f
                setVolume(currentVolume, currentVolume)
            }

            mediaPlayer?.setOnCompletionListener {
                stopAnimation()
                isPlaying = false
                binding.imgPlay.setImageResource(R.drawable.play_button)
            }
        }

        mediaPlayer?.start()
        startRadarAnimation()
        isPlaying = true
        // Ensure you have an appropriate pause vector asset or handle UI switch inside your resources wrapper
        binding.imgPlay.setImageResource(R.drawable.ic_pause)
    }

    private fun pauseSound() {
        mediaPlayer?.pause()
        stopAnimation()
        isPlaying = false
        binding.imgPlay.setImageResource(R.drawable.play_button)
    }

    private fun startRadarAnimation() {
        if (rotateAnimation == null) {
            rotateAnimation = RotateAnimation(
                0f, 360f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
            ).apply {
                interpolator = LinearInterpolator()
                duration = 3000 // Time in milliseconds for one complete rotation cycle
                repeatCount = Animation.INFINITE
            }
        }
        binding.viewRadarOuter.startAnimation(rotateAnimation)
    }

    private fun stopAnimation() {
        binding.viewRadarOuter.clearAnimation()
    }

    override fun onPause() {
        super.onPause()
        // Safeguard audio resource streaming state if the user background app layout spaces
        if (isPlaying) {
            pauseSound()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Completely discharge and clean up native hardware audio driver instances
        mediaPlayer?.apply {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
    }
}