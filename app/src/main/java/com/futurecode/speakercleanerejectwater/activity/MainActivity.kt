package com.futurecode.speakercleanerejectwater.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.utils.Utils.setStatusBarColorWithVersionHandling

class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        //setStatusBarColorWithVersionHandling(R.color.bnv_active, isLightStatusIcon = true)

    }

    fun goToMain() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}