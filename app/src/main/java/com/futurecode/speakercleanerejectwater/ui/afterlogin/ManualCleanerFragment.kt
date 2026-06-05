package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentManualCleanerBinding
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.futurecode.speakercleanerejectwater.ads.interstitial_ad.FullScreenAdsHelper
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.utils.Utils.setAdClickListener
import kotlin.concurrent.thread
import kotlin.math.sin
class ManualCleanerFragment : BaseFragment<FragmentManualCleanerBinding>(FragmentManualCleanerBinding::inflate) {

    private var isCleaning = false
    private var isFrontSelected = false // "Ear" speaker is selected by default in the design

    // Synthesizer Engine Properties (For Real-time Hz adjustments)
    private var audioTrack: AudioTrack? = null
    @Volatile private var isPlayingSynthesizer = false
    private var currentFrequency = 150.0
    private val sampleRate = 44100

    // Preset Audio Media Player (For playing R.raw.normal and R.raw.strong loops)
    private var mediaPlayer: MediaPlayer? = null


    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nativeAdsHelper= NativeAdsHelper(requireActivity())
        fullScreenAdsHelper= FullScreenAdsHelper(requireActivity())


        setupUI()
        setupListeners()
        loadNativeAds()
    }

    private fun setupUI() {
        // Initialize frequency display based on current SeekBar progress
        val initialProgress = binding.sbFrequency.progress
        currentFrequency = if (initialProgress < 100) 100.0 else initialProgress.toDouble()
        binding.tvFrequencyValue.text = "${currentFrequency.toInt()} Hz"
        updateDotRotation(initialProgress)

        // Set initial Tab UI state (Ear active by default)
        updateTabUI()

        // Hide "Safe to stop" hint initially
        binding.tvSafeHint.visibility = View.INVISIBLE

        // Show Native Ad slot
       // showAds(binding.flNativeAd)
    }

    private fun setupListeners() {
        // Back Navigation Button
        binding.btnBack.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            stopCleaning()
            findNavController().navigateUp()
        }

        // Tab Selection: Front (Main Loudspeaker Layout)
        binding.tabFront.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            if (!isFrontSelected) {
                isFrontSelected = true
                updateTabUI()
                updateAudioRouting() // Seamlessly switch audio routing on the fly
            }
        }

        // Tab Selection: Ear (Earpiece Speaker Layout)
        binding.tabEar.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            if (isFrontSelected) {
                isFrontSelected = false
                updateTabUI()
                updateAudioRouting() // Seamlessly switch audio routing on the fly


            }
        }

        // Real-Time Frequency Slider Adjuster
        binding.sbFrequency.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                // Bound the user frequency to a safe cleaning spectrum minimum of 100 Hz
                currentFrequency = if (progress < 100) 100.0 else progress.toDouble()
                binding.tvFrequencyValue.text = "${currentFrequency.toInt()} Hz"
                updateDotRotation(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Main Execution Action Button (Start/Stop)
        binding.btnAction.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            if (isCleaning) {
                stopCleaning()
            } else {

                startCleaning()
            }
        }
    }

    /**
     * Starts the device cleaning engine pipeline loops.
     */
    private fun startCleaning() {
        binding.llTabContainer.visibility= View.GONE
        binding.textRunTwoOrThreeMinutes.visibility= View.VISIBLE
        isCleaning = true
        binding.btnAction.text = getString(R.string.stop_cleaning)
        binding.btnAction.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.red_stop))
        binding.btnAction.setIconResource(R.drawable.ic_stop)
        binding.tvSafeHint.visibility = View.VISIBLE

        // Fire up the multi-channel sound output routing engine
        updateAudioRouting()
    }

    /**
     * Halts all background threads, drops media pipes, and resets execution buttons.
     */
    private fun stopCleaning() {
        binding.llTabContainer.visibility= View.VISIBLE
        binding.textRunTwoOrThreeMinutes.visibility= View.GONE
        isCleaning = false
        binding.btnAction.text = getString(R.string.start_cleaning)
        binding.btnAction.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.primary_blue))
        binding.btnAction.setIconResource(R.drawable.ic_play_arrow)
        binding.tvSafeHint.visibility = View.INVISIBLE

        // Clean release to prevent hardware locks or memory leaks
        stopSynthesizedAudio()
        releaseMediaPlayer()
    }

    /**
     * Determines whether to feed raw preset loops or generate sine waves,
     * while managing Android system stream hardware variables.
     */
    private fun updateAudioRouting() {
        // Reset old processes before deploying new instances
        stopSynthesizedAudio()
        releaseMediaPlayer()

        if (!isCleaning) return

        // Route stream directly into physical channel variables based on configuration
        val audioUsage = if (isFrontSelected) {
            AudioAttributes.USAGE_MEDIA // Main base loudspeaker route target
        } else {
            AudioAttributes.USAGE_VOICE_COMMUNICATION // Earpiece receiver route target
        }

        // Optional Toggle Logic:
        // If your custom app flow checks a threshold parameter or mode to load pre-recorded files:
        val usePresetFilesMode = false // Toggle true if you want 'normal.mp3' or 'strong.mp3' inside manual view

        if (usePresetFilesMode) {
            // Option A: Play raw looped MP3 structures via hardware targets
            val audioResId = if (currentFrequency > 250.0) R.raw.strong else R.raw.normal
            try {
                mediaPlayer = MediaPlayer.create(requireContext(), audioResId).apply {
                    isLooping = true
                    start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            // Option B: Real-time mathematical dynamic frequency wave generator loop
            startLowLatencySynthesizer(audioUsage)
        }
    }

    /**
     * Generates a pure continuous mathematical sine wave directly to hardware streams.
     */
    private fun startLowLatencySynthesizer(audioUsage: Int) {
        if (isPlayingSynthesizer) return
        isPlayingSynthesizer = true

        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(audioUsage)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION) // ✅ FIXED: Works on all Android versions
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack?.play()

        // Background worker loop ensures high-speed audio data operations don't freeze user frame processing layout
        thread(start = true, name = "SpeakerCleanerSynthesizerThread") {
            val buffer = ShortArray(bufferSize)
            var currentAnglePhase = 0.0

            while (isPlayingSynthesizer) {
                for (i in buffer.indices) {
                    buffer[i] = (sin(currentAnglePhase) * Short.MAX_VALUE).toInt().toShort()
                    currentAnglePhase += (2.0 * Math.PI * currentFrequency) / sampleRate

                    if (currentAnglePhase > 2.0 * Math.PI) {
                        currentAnglePhase -= 2.0 * Math.PI
                    }
                }
                audioTrack?.write(buffer, 0, buffer.size)
            }
        }
    }

    private fun stopSynthesizedAudio() {
        isPlayingSynthesizer = false
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        audioTrack = null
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
        val inactiveTextColor = ContextCompat.getColor(requireContext(), R.color.bnv_inactive)
        val activeBg = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tab_selected)
        val inactiveBg = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tab_unselected)

        if (isFrontSelected) {
            binding.tabFront.background = activeBg
            binding.tvTabFront.setTextColor(white)
            binding.ivTabFront.imageTintList = ColorStateList.valueOf(white)

            binding.tabEar.background = inactiveBg
            binding.tvTabEar.setTextColor(inactiveTextColor)
            binding.ivTabEar.imageTintList = ColorStateList.valueOf(inactiveTextColor)
        } else {
            binding.tabFront.background = inactiveBg
            binding.tvTabFront.setTextColor(inactiveTextColor)
            binding.ivTabFront.imageTintList = ColorStateList.valueOf(inactiveTextColor)

            binding.tabEar.background = activeBg
            binding.tvTabEar.setTextColor(white)
            binding.ivTabEar.imageTintList = ColorStateList.valueOf(white)
        }
    }

    private fun updateDotRotation(progress: Int) {
        val maxHz = binding.sbFrequency.max.toFloat()
        val rotation = (progress.toFloat() / maxHz) * 360f
        binding.flIndicator.rotation = rotation
    }


    fun loadNativeAds(){
        nativeAdsHelper = NativeAdsHelper(requireActivity())
        nativeAdsHelper?.showNativeAd(
            nativeBannerAdView = binding.nativeAds3.frame,
            mainLayout = binding.nativeAds3.mainLayout,
            placeholder = binding.nativeAds3.placeholder
        )
    }
    override fun onDestroyView() {
        stopCleaning() // Force release everything on user exit/back press
        super.onDestroyView()
    }
}