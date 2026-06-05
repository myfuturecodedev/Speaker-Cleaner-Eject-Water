package com.futurecode.speakercleanerejectwater.ui.prelogin

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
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

class OnBoardingFragment : BaseFragment<FragmentOnBoardingBinding>(FragmentOnBoardingBinding::inflate) {

    private val viewModel: OnboardingViewModel by viewModels()
    private lateinit var pagerAdapter: OnboardingAdapter

    private lateinit var nativeAdsHelper: NativeAdsHelper
    lateinit var fullScreenAdsHelper: FullScreenAdsHelper

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nativeAdsHelper= NativeAdsHelper(requireActivity())
        fullScreenAdsHelper= FullScreenAdsHelper(requireActivity())

        observeViewModel()
        setupListeners()
    }

    private fun observeViewModel() {
        viewModel.onboardingPages.observe(viewLifecycleOwner) { pages ->
            setupViewPager(pages)
            generateDotsIndicator(pages.size)
            updateDotsIndicator(0)
        }

        viewModel.currentPosition.observe(viewLifecycleOwner) { currentPos ->
            if (binding.vpOnboarding.currentItem != currentPos) {
                binding.vpOnboarding.currentItem = currentPos
            }
            updateDotsIndicator(currentPos)

            // Hide/Show back button based on position
            binding.btnBack.visibility = if (currentPos == 0) View.GONE else View.VISIBLE

            // Update CTA button text
            if (currentPos == viewModel.getPageCount() - 1) {
                binding.btnNext.text = "GET STARTED  →"
            } else {
                binding.btnNext.text = "NEXT  →"
            }
        }
    }

    private fun setupViewPager(pages: List<OnboardingModel>) {
        pagerAdapter = OnboardingAdapter(pages)
        binding.vpOnboarding.apply {
            adapter = pagerAdapter
            getChildAt(0).overScrollMode = View.OVER_SCROLL_NEVER

            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    viewModel.setCurrentPosition(position)
                }
            })
        }
    }

    private fun setupListeners() {
        binding.btnNext.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            val nextPos = binding.vpOnboarding.currentItem + 1
            if (nextPos < viewModel.getPageCount()) {
                viewModel.setCurrentPosition(nextPos)
            } else {
                // Final index reached -> Navigate to Language Screen
                navigateToLanguage()
            }
        }

        binding.btnBack.setAdClickListener(requireActivity(), fullScreenAdsHelper) {
            val prevPos = binding.vpOnboarding.currentItem - 1
            if (prevPos >= 0) {
                viewModel.setCurrentPosition(prevPos)
            }
        }
    }

    private fun navigateToLanguage() {
        // Mark onboarding as done in PrefManager
        (requireActivity().application as? MyApplication)?.prefManager?.isOnboardingDone = true
        (activity as? MainActivity)?.goToMain()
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

    private fun updateDotsIndicator(activePosition: Int) {
        val container = binding.llIndicatorContainer
        for (i in 0 until container.childCount) {
            val selectedDotChild = container.getChildAt(i) as ImageView
            if (i == activePosition) {
                selectedDotChild.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.dot_active))
            } else {
                selectedDotChild.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.dot_inactive))
            }
        }
    }
}

