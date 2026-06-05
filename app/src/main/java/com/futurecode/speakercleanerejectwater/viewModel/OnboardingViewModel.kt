package com.futurecode.speakercleanerejectwater.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.model.OnboardingModel

class OnboardingViewModel : ViewModel() {

    private val _onboardingPages = MutableLiveData<List<OnboardingModel>>()
    val onboardingPages: LiveData<List<OnboardingModel>> = _onboardingPages

    private val _currentPosition = MutableLiveData<Int>(0)
    val currentPosition: LiveData<Int> = _currentPosition

    init {
        loadOnboardingData()
    }

    private fun loadOnboardingData() {
//        _onboardingPages.value = listOf(
//            OnboardingModel(
//                id = 0,
//                //title = "Clean your phone instantly for a faster , smoother experience",
//                title = "Clean your phone instantly for a faster , smoother experience",
//
//                highlightedWords = listOf("Clean"),
//                description = "Remove dust and water from your speakers with high-frequency sound waves.",
//                illustrationRes = R.drawable.img_onboarding_1
//            ),
//            OnboardingModel(
//                id = 1,
//                title = "Quickly remove water and dust for clear sound",
//                highlightedWords = listOf("Quickly remove water"),
//                description = "Remove trapped water and dust instantly to restore loud, crisp, and crystal-clear speaker sound quality.",
//                illustrationRes = R.drawable.img_onboarding_2
//            ),
//            OnboardingModel(
//                id = 2,
//                title = "Delivering an exceptional audio experience to your phone",
//                highlightedWords = listOf("Delivering"),
//                description = "Feel every beat with crystal-clear sound quality. Enjoy immersive music, smooth calls, and enhanced audio performance right from your smartphone.",
//                illustrationRes = R.drawable.img_onboarding_3
//            ),
//            OnboardingModel(
//                id = 3,
//                title = "Use auto for quick cleaning or manual to adjust frequency",
//                highlightedWords = listOf("cleaning", "manual"),
//                description = "Choose automatic cleaning for fast optimization, or switch to manual mode to fine-tune the frequency your way for better sound performance.",
//                illustrationRes = R.drawable.img_onboarding_4
//            )
//        )


        _onboardingPages.value = listOf(
            OnboardingModel(
                id = 0,
                title = R.string.onboarding_title_1,

                highlightedWords = listOf("Clean"),
                description = R.string.onboarding_desc_1,
                illustrationRes = R.drawable.img_onboarding_1
            ),
            OnboardingModel(
                id = 1,
                title = R.string.onboarding_title_2,
                highlightedWords = listOf("Quickly remove water"),
                description = R.string.onboarding_desc_2,
                illustrationRes = R.drawable.img_onboarding_2
            ),
            OnboardingModel(
                id = 2,
                title = R.string.onboarding_title_3,
                highlightedWords = listOf("Delivering"),
                description = R.string.onboarding_desc_3,
                illustrationRes = R.drawable.img_onboarding_3
            ),
            OnboardingModel(
                id = 3,
                title = R.string.onboarding_title_4,
                highlightedWords = listOf("cleaning", "manual"),
                description = R.string.onboarding_desc_4,
                illustrationRes = R.drawable.img_onboarding_4
            )
        )
    }

    fun setCurrentPosition(position: Int) {
        _currentPosition.value = position
    }

    fun getPageCount(): Int = _onboardingPages.value?.size ?: 0
}