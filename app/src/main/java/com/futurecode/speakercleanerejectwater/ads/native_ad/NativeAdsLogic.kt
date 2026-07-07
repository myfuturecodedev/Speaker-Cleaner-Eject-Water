package com.futurecode.speakercleanerejectwater.ads.native_ad

import android.app.Activity

import com.futurecode.speakercleanerejectwater.activity.MyApplication
import com.futurecode.speakercleanerejectwater.utils.PrefManager
import com.futurecode.speakercleanerejectwater.utils.Utils

object NativeAdsLogic {
    private var adNetworkIndex = 0
    private var myPreferenceHelper: PrefManager = MyApplication.app.prefManager


    fun getCurrentAdNetwork(activity: Activity): String {

        try {
//            return "Custom"
            val adNetworks: List<String> = Utils.jsonToStringList(myPreferenceHelper.nativeAdFlow)


            adNetworkIndex = myPreferenceHelper.nativeAdNetworkIndex
            val currentAdNetwork = adNetworks[adNetworkIndex]

            // Increment the index for the next ad network
            adNetworkIndex = (adNetworkIndex + 1) % adNetworks.size
            myPreferenceHelper.nativeAdNetworkIndex = adNetworkIndex

            return currentAdNetwork
        } catch (e: Exception) {
            e.printStackTrace()
            return "Admob"
        }


    }

}
