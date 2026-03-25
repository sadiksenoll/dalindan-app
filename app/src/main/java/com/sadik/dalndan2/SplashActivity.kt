package com.sadik.dalndan2

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import androidx.activity.ComponentActivity

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val splashImage = findViewById<ImageView>(R.id.splashImage)
        val leftSelectArea = findViewById<View>(R.id.leftSelectArea)
        val rightSelectArea = findViewById<View>(R.id.rightSelectArea)
        val handler = Handler(Looper.getMainLooper())

        leftSelectArea.setOnClickListener {
            startActivity(Intent(this, MusteriActivity::class.java))
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        rightSelectArea.setOnClickListener {
            startActivity(Intent(this, UreticiCityListActivity::class.java))
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        handler.postDelayed({
            splashImage.setImageResource(R.drawable.sec)
            leftSelectArea.isEnabled = true
            rightSelectArea.isEnabled = true
        }, 1500L)
    }
}
