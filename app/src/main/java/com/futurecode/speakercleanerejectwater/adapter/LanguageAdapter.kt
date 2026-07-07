package com.futurecode.speakercleanerejectwater.adapter

import android.app.Activity
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.futurecode.speakercleanerejectwater.utils.AdViewTypeManager
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.databinding.ItemLanguageRowBinding
import com.futurecode.speakercleanerejectwater.databinding.ItemNativeAdsAdapterBinding
import com.futurecode.speakercleanerejectwater.model.LanguageModel

class LanguageAdapter(
    private val activity: Activity,
    private val onItemClick: (LanguageModel) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items = listOf<Any>()

    fun submitList(newList: List<Any>) {
        this.items = newList
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        val item = items[position]
        return if (item is String && item == "AD_UNIT") {
            AdViewTypeManager.TYPE_AD
        } else {
            AdViewTypeManager.TYPE_ITEM
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == AdViewTypeManager.TYPE_AD) {
            val adBinding = ItemNativeAdsAdapterBinding.inflate(inflater, parent, false)
            AdViewHolder(adBinding)
        } else {
            val binding = ItemLanguageRowBinding.inflate(inflater, parent, false)
            LanguageViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is LanguageViewHolder) {
            holder.bind(items[position] as LanguageModel)
        } else if (holder is AdViewHolder) {
            holder.bindAd()
        }
    }

    override fun getItemCount(): Int = items.size

    inner class LanguageViewHolder(private val binding: ItemLanguageRowBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: LanguageModel) {
            binding.apply {
                val context = itemView.context

                tvNativeName.text = context.getString(model.nativeName)
                tvCountrySub.text = context.getString(model.localizedCountry)
                imgFlag.setImageResource(model.flagIconRes)

                // Render styles accurately based on current selected model states
                if (model.isSelected) {
                    cvRowRoot.strokeColor = Color.parseColor("#3B82F6")
                    cvRowRoot.setCardBackgroundColor(Color.parseColor("#F4F8FF"))
                    ivCheckboxState.setImageResource(R.drawable.select_lan)
                    ivCheckboxState.clearColorFilter() // Clear default unselected tints
                } else {
                    cvRowRoot.strokeColor = Color.parseColor("#E2E8F0")
                    cvRowRoot.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
                    ivCheckboxState.setImageResource(R.drawable.ic_checkbox_unselected)
                    ivCheckboxState.setColorFilter(Color.parseColor("#CBD5E1"))
                }

                root.setOnClickListener {
                    // 1. Loop through data list to reset the previous selection
                    items.forEach { item ->
                        if (item is LanguageModel) {
                            item.isSelected = false
                        }
                    }

                    // 2. Apply explicit selection values to the clicked card model layout
                    model.isSelected = true

                    // 3. Force structural layout redraw loops to apply the new styling states instantly
                    notifyDataSetChanged()

                    // 4. Pass the verified language instance back down to the fragment layout controller
                    onItemClick(model)
                }
            }
        }
    }

    inner class AdViewHolder(val binding: ItemNativeAdsAdapterBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bindAd() {
            NativeAdsHelper(activity).showNativeAd(
                binding.frameLayout,
                binding.relativeLayout,
                binding.placeholder
            )
        }
    }
}