package com.futurecode.speakercleanerejectwater.ui.prelogin

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.activity.MainActivity
import com.futurecode.speakercleanerejectwater.activity.MyApplication
import com.futurecode.speakercleanerejectwater.adapter.OnboardingAdapter
import com.futurecode.speakercleanerejectwater.ads.interstitial_ad.FullScreenAdsHelper
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentOnBoardingBinding
import com.futurecode.speakercleanerejectwater.model.OnboardingModel
import com.futurecode.speakercleanerejectwater.utils.Utils.setAdClickListener
import com.futurecode.speakercleanerejectwater.viewModel.OnboardingViewModel
import com.futurecode.speakercleanerejectwater.ads.adpager.AdEnabledPagerMapper
import com.futurecode.speakercleanerejectwater.ads.adpager.AdPagerItem
import com.futurecode.speakercleanerejectwater.ads.adpager.AdPagerPlacementConfig
import com.futurecode.speakercleanerejectwater.ads.adpager.AdPagerTimerController
import com.futurecode.speakercleanerejectwater.ads.ads_new.ExistingNativeAdPageLoader
import com.futurecode.speakercleanerejectwater.ads.ads_new.NativeAdPagerController


class OnBoardingFragment : BaseFragment<FragmentOnBoardingBinding>(FragmentOnBoardingBinding::inflate) {

    private val viewModel: OnboardingViewModel by viewModels()
    private lateinit var pagerAdapter: OnboardingAdapter

    // ✅ Ad and Timer configuration managers added
    private var timerController: AdPagerTimerController? = null

    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper

    // VIEW PAGER MANAGED CALLBACK
    private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            super.onPageSelected(position)
            if (::pagerAdapter.isInitialized) {
                pagerAdapter.onPageSelected(position)
                updateUIForPosition(position)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nativeAdsHelper = NativeAdsHelper(requireActivity())
        fullScreenAdsHelper = FullScreenAdsHelper(requireActivity())

        observeViewModel()
        setupListeners()
    }

    private fun observeViewModel() {
        viewModel.onboardingPages.observe(viewLifecycleOwner) { pages ->
            if (pages != null && pages.isNotEmpty()) {
                setupViewPager(pages)
                // Generate dots strictly matched with real onboarding data size
                generateDotsIndicator(pages.size)
            }
        }

        // Standard sync alignment tracking position values
        viewModel.currentPosition.observe(viewLifecycleOwner) { currentPos ->
            if (binding.vpOnboarding.currentItem != currentPos && currentPos < pagerAdapter.itemCount) {
                binding.vpOnboarding.currentItem = currentPos
            }
            updateUIForPosition(binding.vpOnboarding.currentItem)
        }
    }

    private fun setupViewPager(pages: List<OnboardingModel>) {
        // 1. Setup global configuration positioning parameters for Ad Injections

        var isAdsEnabled = !MyApplication.app.prefManager.adsOff

        val adConfig = AdPagerPlacementConfig(
            adsEnabled = isAdsEnabled,
            timerAdPagerPositions = setOf(1, 3,5), // Positions where native ads inject automatically
            timerUnlockDurationMs = 3_000L
        )


        // 2. Wrap internal list layers via generic architecture models safely
        val pagerItems = AdEnabledPagerMapper.build(pages, adConfig)
        val nativeAdPagerController = NativeAdPagerController(ExistingNativeAdPageLoader(requireActivity()))

        val pagerTimerController = AdPagerTimerController()
        timerController = pagerTimerController

        // 3. Instantiate structural Adapter with controllers hooks mapping
        pagerAdapter = OnboardingAdapter(
            activity = requireActivity(),
            list = pagerItems,
            nativeAdPagerController = nativeAdPagerController,
            timerController = pagerTimerController,
            onAdAdvanceRequested = { position ->
                pagerAdapter.nextPositionAfter(position)?.let { nextPosition ->
                    binding.vpOnboarding.setCurrentItem(nextPosition, true)
                }
            },
            onContentContinueRequested = { position ->
                handleForwardNavigation(position)
            }
        )

        binding.vpOnboarding.apply {
            adapter = pagerAdapter
            getChildAt(0).overScrollMode = View.OVER_SCROLL_NEVER
            offscreenPageLimit = 3
            unregisterOnPageChangeCallback(pageChangeCallback) // Clear stack duplicate entries
            registerOnPageChangeCallback(pageChangeCallback)
        }

        binding.vpOnboarding.post {
            if (isAdded && ::pagerAdapter.isInitialized) {
                val currentItemIndex = binding.vpOnboarding.currentItem
                pagerAdapter.onPageSelected(currentItemIndex)
                updateUIForPosition(currentItemIndex)
            }
        }
    }

    private fun setupListeners() {
        binding.btnNext.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            handleForwardNavigation(binding.vpOnboarding.currentItem)
        }

        binding.btnBack.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            val prevPos = binding.vpOnboarding.currentItem - 1
            if (prevPos >= 0) {
                binding.vpOnboarding.setCurrentItem(prevPos, true)
            }
        }
    }

    private fun handleForwardNavigation(position: Int) {
        if (pagerAdapter.isLastContentPage(position)) {
            navigateToLanguage()
        } else {
            pagerAdapter.nextPositionAfter(position)?.let { nextPosition ->
                binding.vpOnboarding.setCurrentItem(nextPosition, true)
            }
        }
    }

    // ✅ FIXED: Pure Visibility & Visual Control Blocks for Onboarding flows
    private fun updateUIForPosition(position: Int) {
        if (!isAdded || !::pagerAdapter.isInitialized) return

        val item = pagerAdapter.list.getOrNull(position)

        if (item is AdPagerItem.Content) {
            // Show standard elements on onboarding pages
            binding.llIndicatorContainer.visibility = View.VISIBLE
            binding.btnNext.visibility = View.VISIBLE

            // Map indexes safely to block buttons hidden states correctly
            val contentIndices = pagerAdapter.list.indices.filter { pagerAdapter.list[it] is AdPagerItem.Content }
            val visualActiveIndex = contentIndices.indexOf(position)

            binding.btnBack.visibility = if (visualActiveIndex == 0) View.GONE else View.VISIBLE
            updateDotsIndicator(position)

            // Dynamic text processing logic
            if (pagerAdapter.isLastContentPage(position)) {
                binding.btnNext.text = "GET STARTED  →"
            } else {
                binding.btnNext.text = "NEXT  →"
            }
        } else {
            // Hide standard controls cleanly when on Ad Pages
            binding.llIndicatorContainer.visibility = View.GONE
            binding.btnNext.visibility = View.GONE
            binding.btnBack.visibility = View.GONE
        }
    }

    private fun navigateToLanguage() {
        if (!isAdded) return
        findNavController().navigate(R.id.action_onBoardingFragment_to_questionnaireFragment)
    }

    private fun generateDotsIndicator(count: Int) {
        binding.llIndicatorContainer.removeAllViews()
        val elementParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(
                resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._4sdp),
                0,
                resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._4sdp),
                0
            )
        }

        for (i in 0 until count) {
            val dotView = ImageView(requireContext())
            dotView.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.dot_inactive))
            binding.llIndicatorContainer.addView(dotView, elementParams)
        }
    }

    private fun updateDotsIndicator(position: Int) {
        val container = binding.llIndicatorContainer

        // Filter actual indicator layout dots using local un-interrupted items indices
        val contentIndices = pagerAdapter.list.indices.filter { pagerAdapter.list[it] is AdPagerItem.Content }
        val visualActiveIndex = contentIndices.indexOf(position)

        for (i in 0 until container.childCount) {
            val selectedDotChild = container.getChildAt(i) as ImageView
            if (i == visualActiveIndex) {
                selectedDotChild.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.dot_active))
            } else {
                selectedDotChild.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.dot_inactive))
            }
        }
    }

    override fun onDestroyView() {
        binding.vpOnboarding.unregisterOnPageChangeCallback(pageChangeCallback)
        if (::pagerAdapter.isInitialized) {
            pagerAdapter.release()
        }
        timerController?.clear()
        timerController = null
        super.onDestroyView()
    }
}
