package com.futurecode.speakercleanerejectwater.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.futurecode.speakercleanerejectwater.databinding.ItemDiagnosticPageBinding
import com.futurecode.speakercleanerejectwater.model.DiagnosticPageModel

class DiagnosticPagerAdapter(
    private val activity: Activity,
    private val pages: List<DiagnosticPageModel>,
    private val onPageInteraction: (position: Int) -> Unit
) : RecyclerView.Adapter<DiagnosticPagerAdapter.PageViewHolder>() {

    class PageViewHolder(val binding: ItemDiagnosticPageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        return PageViewHolder(
            ItemDiagnosticPageBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        val page = pages[position]
        holder.binding.tvDiagTitle1.text = page.titleLine1
        holder.binding.tvDiagTitle2.text = page.titleLine2
        holder.binding.tvDiagDescription.text = page.description
        holder.binding.ivDiagIllustration.setImageResource(page.illustrationResId)

        val optionsAdapter = DiagnosticOptionsAdapter(
            activity,
            page.isMultiSelect
        ) {
            onPageInteraction(holder.adapterPosition)
        }

        holder.binding.rvDiagOptions.layoutManager =
            LinearLayoutManager(holder.binding.root.context)
        holder.binding.rvDiagOptions.isNestedScrollingEnabled = false
        holder.binding.rvDiagOptions.adapter = optionsAdapter
        val mixedListWithAds = mutableListOf<Any>()

        page.options.forEachIndexed { index, languageModel ->
            mixedListWithAds.add(languageModel)
            if (index == 1) {
                mixedListWithAds.add("AD_UNIT")
            }
        }
        optionsAdapter.submitList(mixedListWithAds)
    }

    override fun getItemCount(): Int = pages.size
}
