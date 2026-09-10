package com.futurecode.speakercleanerejectwater.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.ads.native_ad.NativeAdsHelper
import com.futurecode.speakercleanerejectwater.databinding.ItemDiagnosticOptionBinding
import com.futurecode.speakercleanerejectwater.databinding.ItemNativeAdsAdapterBinding
import com.futurecode.speakercleanerejectwater.model.DiagnosticOption
import com.futurecode.speakercleanerejectwater.utils.AdViewTypeManager

class DiagnosticOptionsAdapter(
    private val activity: Activity,
    private val isMultiSelect: Boolean,
    private val onSelectionChanged: () -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items = listOf<Any>()

    // Use this to pass list with "AD_UNIT" string strings or items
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
            val binding = ItemDiagnosticOptionBinding.inflate(inflater, parent, false)
            DiagnosticOptionViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is DiagnosticOptionViewHolder) {
            holder.bind(items[position] as DiagnosticOption, position)
        } else if (holder is AdViewHolder) {
            holder.bindAd()
        }
    }

    override fun getItemCount(): Int = items.size

    inner class DiagnosticOptionViewHolder(private val binding: ItemDiagnosticOptionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DiagnosticOption, position: Int) {
            binding.tvOptionText.text = item.text
            binding.ivOptionIcon.setImageResource(item.iconResId)

            if (item.isSelected) {
                binding.clOptionRoot.setBackgroundResource(R.drawable.bg_diag_option_selected)
                binding.ivCheckbox.setImageResource(R.drawable.ic_checked)
            } else {
                binding.clOptionRoot.setBackgroundResource(R.drawable.bg_diag_option_unselected)
                binding.ivCheckbox.setImageResource(R.drawable.ic_diag_unchecked)
            }

            binding.clOptionRoot.setOnClickListener {
                if (isMultiSelect) {
                    item.isSelected = !item.isSelected
                    notifyItemChanged(position)
                } else {
                    // Loop through to unselect other DiagnosticOption types only, skip AD strings
                    items.forEach { option ->
                        if (option is DiagnosticOption) {
                            option.isSelected = false
                        }
                    }
                    item.isSelected = true
                    notifyDataSetChanged()
                }
                onSelectionChanged()
            }
        }
    }

    inner class AdViewHolder(val binding: ItemNativeAdsAdapterBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bindAd() {
            NativeAdsHelper(activity).showNativeAd(
                binding.frameLayout,
                binding.relativeLayout,
                binding.placeholder
            )
        }
    }
}