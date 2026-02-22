package com.krishna.cofeeshop

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.krishna.cofeeshop.databinding.ActivityAboutUsBinding

class AboutUsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAboutUsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutUsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.githubBtn.setOnClickListener {
            openUrl("https://github.com/Krishna67890")
        }

        binding.youtubeBtn.setOnClickListener {
            openUrl("https://www.youtube.com/@atharva_gaming_yt")
        }

        binding.linkedinBtn.setOnClickListener {
            openUrl("https://www.linkedin.com/in/krishna-patil-rajput-b66b03340")
        }

        binding.linktreeBtn.setOnClickListener {
            openUrl("https://linktr.ee/KRISHNACODERS")
        }

        binding.instagramBtn.setOnClickListener {
            openUrl("https://www.instagram.com/mr.krishna_patil_12")
        }

        binding.bloggerBtn.setOnClickListener {
            openUrl("https://krishnablogy.blogspot.com/")
        }
    }

    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }
}
