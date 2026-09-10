package com.futurecode.speakercleanerejectwater.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.futurecode.speakercleanerejectwater.R
import com.google.android.material.bottomnavigation.BottomNavigationView

import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import androidx.navigation.NavController
import com.futurecode.speakercleanerejectwater.databinding.ActivityHomeBinding
import com.futurecode.speakercleanerejectwater.utils.Utils.setStatusBarColorWithVersionHandling

class HomeActivity : BaseActivity() {

    // View Binding instance parameter
    private lateinit var binding: ActivityHomeBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Initialize View Binding layout node graph tree
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //setStatusBarColor(R.color.primary_blue, isLightStatusIcons = true)

        // Example: Red status bar background with light text icons
        //setStatusBarColorWithVersionHandling(R.color.bnv_active, isLightStatusIcon = true)

        // 2. Initialize Jetpack Navigation
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // 3. Set Up Listeners and Trackers
        setupNavigationClickListeners()
        setupNavigationDestinationTracker()

        updateBottomNavUI(isHomeSelected = true)
    }

    private fun setupNavigationClickListeners() {
        // Accessing child views cleanly via the auto-generated include binding reference wrapper
        binding.includeBottomNav.tabHome.setOnClickListener {
            navController.navigate(R.id.homeFragment)
        }

        binding.includeBottomNav.tabTips.setOnClickListener {
            navController.navigate(R.id.tipsFragment)
        }
    }

    private fun setupNavigationDestinationTracker() {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.homeFragment -> updateBottomNavUI(isHomeSelected = true)
                R.id.tipsFragment -> updateBottomNavUI(isHomeSelected = false)
            }
        }
    }

    private fun updateBottomNavUI(isHomeSelected: Boolean) {
        // Scoping view updates within the include layout block to keep the code clean
        binding.includeBottomNav.apply {
            // Toggle active background pill states
            llHomePill.isSelected = isHomeSelected
            llTipsPill.isSelected = !isHomeSelected

            // Toggle active bottom blue strip bars
            viewHomeIndicator.visibility = if (isHomeSelected) View.VISIBLE else View.INVISIBLE
            viewTipsIndicator.visibility = if (!isHomeSelected) View.VISIBLE else View.INVISIBLE

            // Custom design colors
            val colorActive = Color.parseColor("#4D7BF3")
            val colorInactive = Color.parseColor("#94A3B8")

            // Format Home Text and Icon
            ivHomeIcon.setColorFilter(if (isHomeSelected) colorActive else colorInactive)
            tvHomeText.setTextColor(if (isHomeSelected) colorActive else colorInactive)
            tvHomeText.typeface = if (isHomeSelected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT

            // Format Tips Text and Icon
            ivTipsIcon.setColorFilter(if (!isHomeSelected) colorActive else colorInactive)
            tvTipsText.setTextColor(if (!isHomeSelected) colorActive else colorInactive)
            tvTipsText.typeface = if (!isHomeSelected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController?.navigateUp() ?: super.onSupportNavigateUp()
    }
}