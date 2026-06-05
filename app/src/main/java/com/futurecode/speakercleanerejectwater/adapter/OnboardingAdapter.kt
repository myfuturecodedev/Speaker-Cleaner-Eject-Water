package com.futurecode.speakercleanerejectwater.adapter

import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.futurecode.speakercleanerejectwater.databinding.ItemOnboardingPageBinding
import com.futurecode.speakercleanerejectwater.model.OnboardingModel

class OnboardingAdapter(
    private val items: List<OnboardingModel>
) : RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardingViewHolder {
        val binding = ItemOnboardingPageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OnboardingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OnboardingViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class OnboardingViewHolder(
        private val binding: ItemOnboardingPageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(model: OnboardingModel) {
            binding.apply {
                val context = itemView.context

                // ✅ FIXED: Resolve descriptions and illustrations using Context
                tvOnboardingDesc.text = context.getString(model.description)
                ivIllustration.setImageResource(model.illustrationRes)

                // ✅ FIXED: Fetch actual raw String from Resource ID before running indexing operations
                val resolvedTitle = context.getString(model.title)
                val spannableBuilder = SpannableStringBuilder(resolvedTitle)
                val accentBlue = Color.parseColor("#4D7BF3")

                model.highlightedWords.forEach { word ->
                    val startIndex = resolvedTitle.indexOf(word)
                    if (startIndex != -1) {
                        spannableBuilder.setSpan(
                            ForegroundColorSpan(accentBlue),
                            startIndex,
                            startIndex + word.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    }
                }

                tvOnboardingTitle.text = spannableBuilder
            }
        }


    }
}