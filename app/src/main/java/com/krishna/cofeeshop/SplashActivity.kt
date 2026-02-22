package com.krishna.cofeeshop

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.krishna.cofeeshop.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Loading the image from drawable
        binding.splashImg.setImageResource(R.drawable.restaurent)

        // Applying cinematic zoom-in animation to the restaurant image
        val zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in)
        binding.splashImg.startAnimation(zoomIn)

        // Adding fade-in animation to the text and button
        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        binding.titleTxt.startAnimation(fadeIn)
        binding.startBtn.startAnimation(fadeIn)

        binding.startBtn.setOnClickListener {
            checkUserStatus()
        }
    }

    private fun checkUserStatus() {
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("userName", "")
        
        // If username is empty or "KRISHNA PATIL RAJPUT" (demo), go to login to allow fresh login
        if (userName.isNullOrEmpty()) {
            startActivity(Intent(this, LoginActivity::class.java))
        } else {
            startActivity(Intent(this, MainActivity::class.java))
        }
        finish()
    }
}
