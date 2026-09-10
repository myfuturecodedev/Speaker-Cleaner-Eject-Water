package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.activity.MainActivity
import com.futurecode.speakercleanerejectwater.adapter.DiagnosticPagerAdapter
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentQuestionnaireBinding
import com.futurecode.speakercleanerejectwater.model.DiagnosticOption
import com.futurecode.speakercleanerejectwater.model.DiagnosticPageModel

class QuestionnaireFragment : BaseFragment<FragmentQuestionnaireBinding>(
    FragmentQuestionnaireBinding::inflate) {

    private lateinit var pagerAdapter: DiagnosticPagerAdapter
    private val questions by lazy { buildQuestions() }

    private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            updateDots(position)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupQuestionnaire()
        setupListeners()
    }

    private fun setupQuestionnaire() {
        pagerAdapter = DiagnosticPagerAdapter(
            requireActivity(),
            pages = questions,
            onPageInteraction = {
                // Selection is stored directly in each page option model.
            }
        )

        binding.vpQuestionnaire.apply {
            adapter = pagerAdapter
            isUserInputEnabled = false
            offscreenPageLimit = 1
            getChildAt(0).overScrollMode = View.OVER_SCROLL_NEVER
            registerOnPageChangeCallback(pageChangeCallback)
        }

        generateDots(questions.size)
        updateDots(0)
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            val previousPosition = binding.vpQuestionnaire.currentItem - 1
            if (previousPosition >= 0) {
                binding.vpQuestionnaire.setCurrentItem(previousPosition, true)
            } else {
                findNavController().navigateUp()
            }
        }

        binding.btnNext.setOnClickListener {
            val nextPosition = binding.vpQuestionnaire.currentItem + 1
            if (nextPosition < questions.size) {
                binding.vpQuestionnaire.setCurrentItem(nextPosition, true)
            } else {
                prefManager.isOnboardingDone = true
                (activity as? MainActivity)?.goToMain()
            }
        }
    }

    private fun generateDots(count: Int) {
        binding.llIndicatorContainer.removeAllViews()
        val params = LinearLayout.LayoutParams(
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

        repeat(count) {
            val dot = ImageView(requireContext())
            dot.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.dot_inactive))
            binding.llIndicatorContainer.addView(dot, params)
        }
    }

    private fun updateDots(position: Int) {
        for (index in 0 until binding.llIndicatorContainer.childCount) {
            val dot = binding.llIndicatorContainer.getChildAt(index) as ImageView
            val drawable = if (index == position) R.drawable.dot_active else R.drawable.dot_inactive
            dot.setImageDrawable(ContextCompat.getDrawable(requireContext(), drawable))
        }
    }

    override fun onDestroyView() {
        if (::pagerAdapter.isInitialized) {
            binding.vpQuestionnaire.unregisterOnPageChangeCallback(pageChangeCallback)
        }
        super.onDestroyView()
    }

    private fun buildQuestions(): List<DiagnosticPageModel> {
        return listOf(
            DiagnosticPageModel(
                titleLine1 = getString(R.string.questionnaire_water_title_line_1),
                titleLine2 = getString(R.string.questionnaire_water_title_line_2),
                description = getString(R.string.questionnaire_water_description),
                illustrationResId = R.drawable.question_inside_main,
                options = listOf(
                    DiagnosticOption(1, getString(R.string.questionnaire_option_phone_wet), R.drawable.question1, true),
                    DiagnosticOption(2, getString(R.string.questionnaire_option_just_checking), R.drawable.question2)
                )
            ),
            DiagnosticPageModel(
                titleLine1 = getString(R.string.questionnaire_speaker_title_line_1),
                titleLine2 = getString(R.string.questionnaire_speaker_title_line_2),
                description = getString(R.string.questionnaire_speaker_description),
                illustrationResId = R.drawable.speaker_problem_main,
                options = listOf(
                    DiagnosticOption(1, getString(R.string.questionnaire_option_muffled_sound), R.drawable.question3, true),
                    DiagnosticOption(2, getString(R.string.questionnaire_option_water_noise), R.drawable.question4),
                    DiagnosticOption(3, getString(R.string.questionnaire_option_low_volume), R.drawable.question5),
                    DiagnosticOption(4, getString(R.string.questionnaire_option_crackling_sound), R.drawable.question6),
                    DiagnosticOption(5, getString(R.string.questionnaire_option_sounds_fine), R.drawable.question2)
                )
            ),
            DiagnosticPageModel(
                titleLine1 = getString(R.string.questionnaire_source_title_line_1),
                titleLine2 = getString(R.string.questionnaire_source_title_line_2),
                description = getString(R.string.questionnaire_source_description),
                illustrationResId = R.drawable.water_reach_main,
                options = listOf(
                    DiagnosticOption(1, getString(R.string.questionnaire_option_dropped_water), R.drawable.question6, true),
                    DiagnosticOption(2, getString(R.string.questionnaire_option_used_rain), R.drawable.question7),
                    DiagnosticOption(3, getString(R.string.questionnaire_option_near_pool), R.drawable.question8),
                    DiagnosticOption(4, getString(R.string.questionnaire_option_not_sure), R.drawable.question9)
                )
            )
        )
    }

}
