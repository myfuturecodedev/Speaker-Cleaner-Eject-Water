package com.futurecode.speakercleanerejectwater.ui.prelogin
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.PendingPurchasesParams
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.activity.MainActivity
import com.futurecode.speakercleanerejectwater.base.BaseFragment
import com.futurecode.speakercleanerejectwater.databinding.FragmentSplashBinding
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.suspendCancellableCoroutine

class SplashFragment : BaseFragment<FragmentSplashBinding>(FragmentSplashBinding::inflate) {

    private lateinit var billingClient: BillingClient

    private val premiumIds = setOf(
        "premium_weekly",
        "premium_monthly",
        "premium_quarterly"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Billing Client
        billingClient = BillingClient.newBuilder(requireContext())
            .setListener { _, _ -> }
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .build()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Run both minimum timing delay and billing check in parallel using coroutines
        viewLifecycleOwner.lifecycleScope.launch {
            val minDelayJob = async { delay(3000L) } // 3 Seconds branding delay
            val premiumJob = async { refreshPremiumStatus() }

            minDelayJob.await()
            premiumJob.await()

            if (isAdded) {
                checkNavigation()
            }
        }
    }

    private suspend fun refreshPremiumStatus() = suspendCancellableCoroutine<Unit> { cont ->
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    billingClient.queryPurchasesAsync(
                        QueryPurchasesParams.newBuilder()
                            .setProductType(BillingClient.ProductType.SUBS)
                            .build()
                    ) { billingResult, purchases ->

                        val hasPremium = billingResult.responseCode == BillingClient.BillingResponseCode.OK &&
                                purchases.any { purchase ->
                                    purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                                            purchase.products.any { it in premiumIds }
                                }

                        Log.d("SplashBilling", "User Premium Status: $hasPremium")
                        prefManager.isUserHasPremium = hasPremium

                        if (cont.isActive) cont.resume(Unit) {}
                    }
                } else {
                    prefManager.isUserHasPremium = false
                    if (cont.isActive) cont.resume(Unit) {}
                }
            }

            override fun onBillingServiceDisconnected() {
                prefManager.isUserHasPremium = false
                if (cont.isActive) cont.resume(Unit) {}
            }
        })
    }

    private fun checkNavigation() {
//        if (prefManager.isOnboardingDone) {
//            (activity as? MainActivity)?.goToMain()
//        }else if (prefManager.isLanguageSelectedFirstTime){
//            findNavController().navigate(R.id.action_splashFragment_to_onBoardingFragment)
//        }
//        else {
//            findNavController().navigate(R.id.action_splashFragment_to_languageFragment)
//        }


        if (!isAdded) return
        findNavController().navigate(
            R.id.action_splashFragment_to_languageFragment,
            Bundle().apply { putString("from", "auth") }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::billingClient.isInitialized) {
            billingClient.endConnection()
        }
    }
}


