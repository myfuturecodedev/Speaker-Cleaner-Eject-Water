package com.futurecode.speakercleanerejectwater.ui.afterlogin

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.activity.MyApplication
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentPremiumBinding
import com.futurecode.speakercleanerejectwater.googleBilling.BillingManager
import com.google.android.material.card.MaterialCardView

class PremiumFragment : BaseFragment<FragmentPremiumBinding>(FragmentPremiumBinding::inflate) {

    private enum class Plan {
        WEEKLY, MONTHLY, QUARTERLY
    }

    private var selectedPlan = Plan.QUARTERLY
    private lateinit var billingManager: BillingManager

    // FIXED: Removed the broken onCreateView override entirely.
    // BaseFragment automatically handles layout inflation safely for you.

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // FIXED: Initialize your BillingManager here when view states are 100% bound
        initBillingManager()

        setupListeners()
        updatePlanUI()

        binding.tvWeeklyPrice.text = prefManager.weekly
        binding.tvMonthlyPrice.text = prefManager.monthly
        binding.tvYearlyPrice.text = prefManager.quartly
    }

    private fun initBillingManager() {
        billingManager = BillingManager(requireActivity(), onPurchaseFailure = { reason ->
            MyApplication.app.prefManager.isUserHasPremium = false
            Toast.makeText(requireContext(), "Purchase Failed: $reason", Toast.LENGTH_SHORT).show()
        }, onPurchaseSuccess = {
            MyApplication.app.prefManager.isUserHasPremium = true
            Toast.makeText(requireContext(), "Purchase Successful", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        })

        billingManager.startConnection()
    }

    private fun setupListeners() {
        binding.btnClose.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.cvWeekly.setOnClickListener {
            selectedPlan = Plan.WEEKLY
            updatePlanUI()
        }

        binding.cvMonthly.setOnClickListener {
            selectedPlan = Plan.MONTHLY
            updatePlanUI()
        }

        binding.cvYearly.setOnClickListener {
            selectedPlan = Plan.QUARTERLY
            updatePlanUI()
        }

        binding.btnAction.setOnClickListener {
            Log.d("selectedPlan", "setupListeners: $selectedPlan")
            launchPurchase(selectedPlan)
        }
    }

    private fun updatePlanUI() {
        val primaryBlue = ContextCompat.getColor(requireContext(), R.color.primary_blue)
        val textDark = ContextCompat.getColor(requireContext(), R.color.text_dark)
        val textGray = ContextCompat.getColor(requireContext(), R.color.text_gray)

        resetCard(binding.cvWeekly, binding.rbWeekly, binding.tvWeeklyTitle, binding.tvWeeklyPrice, binding.tvWeeklyUnit, binding.tvWeeklyDesc, textDark, primaryBlue, textGray)
        resetCard(binding.cvMonthly, binding.rbMonthly, binding.tvMonthlyTitle, binding.tvMonthlyPrice, binding.tvMonthlyUnit, binding.tvMonthlyDesc, textDark, primaryBlue, textGray)
        resetCard(binding.cvYearly, binding.rbYearly, binding.tvYearlyTitle, binding.tvYearlyPrice, binding.tvYearlyUnit, binding.tvYearlyDesc, textDark, primaryBlue, textGray)

        when (selectedPlan) {
            Plan.WEEKLY -> {
                applySelectedStyle(binding.cvWeekly, binding.rbWeekly)
                binding.btnAction.text = getString(R.string.upgrade)
            }
            Plan.MONTHLY -> {
                applySelectedStyle(binding.cvMonthly, binding.rbMonthly)
                binding.btnAction.text = getString(R.string.upgrade)
            }
            Plan.QUARTERLY -> {
                applySelectedStyle(binding.cvYearly, binding.rbYearly)
                binding.btnAction.text = getString(R.string.upgrade)
            }
        }
    }

    private fun resetCard(
        card: MaterialCardView,
        rb: RadioButton,
        title: TextView,
        price: TextView,
        unit: TextView,
        desc: TextView,
        titleColor: Int,
        priceColor: Int,
        grayColor: Int
    ) {
        card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.white))
        card.strokeColor = ContextCompat.getColor(requireContext(), R.color.white)
        card.cardElevation = resources.getDimension(com.intuit.sdp.R.dimen._2sdp)
        rb.isChecked = false
        rb.buttonTintList = ColorStateList.valueOf(priceColor)
        title.setTextColor(titleColor)
        price.setTextColor(priceColor)
        unit.setTextColor(grayColor)
        desc.setTextColor(grayColor)
    }

    private fun applySelectedStyle(card: MaterialCardView, rb: RadioButton) {
        card.strokeColor = ContextCompat.getColor(requireContext(), R.color.primary_blue)
        card.cardElevation = resources.getDimension(com.intuit.sdp.R.dimen._4sdp)
        rb.isChecked = true
    }

    private fun launchPurchase(plan: Plan) {
        val productId = when (plan) {
            Plan.WEEKLY -> BillingManager.PRODUCT_WEEKLY
            Plan.MONTHLY -> BillingManager.PRODUCT_MONTHLY
            Plan.QUARTERLY -> BillingManager.PRODUCT_QUARTERLY
        }
        billingManager.launchPurchaseFlow(productId)
    }
}