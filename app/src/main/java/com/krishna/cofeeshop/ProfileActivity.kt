package com.krishna.cofeeshop

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.krishna.cofeeshop.databinding.ActivityProfileBinding
import kotlin.system.exitProcess

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private var isUpdatingBackground = false

    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val uri = result.data?.data
            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            
            if (isUpdatingBackground) {
                uri?.let {
                    Glide.with(this).load(it).into(binding.backImg)
                    prefs.edit().putString("userBackUri", it.toString()).apply()
                    Toast.makeText(this, "Background photo updated", Toast.LENGTH_SHORT).show()
                }
            } else {
                uri?.let {
                    binding.profilePic.setImageURI(it)
                    prefs.edit().putString("userImageUri", it.toString()).apply()
                    Toast.makeText(this, "Profile photo updated", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadUserData()

        binding.editPhotoBtn.setOnClickListener {
            isUpdatingBackground = false
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImage.launch(intent)
        }

        binding.backImg.setOnClickListener {
            isUpdatingBackground = true
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImage.launch(intent)
        }

        binding.profilePic.setOnClickListener {
            showImageZoom()
        }

        binding.saveBtn.setOnClickListener {
            saveUserData()
        }

        binding.aboutUsBtn.setOnClickListener {
            startActivity(Intent(this, AboutUsActivity::class.java))
        }

        binding.mapBtn.setOnClickListener {
            val address = binding.addressEditText.text.toString()
            if (address.isNotEmpty()) {
                val gmmIntentUri = Uri.parse("geo:0,0?q=${Uri.encode(address)}")
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")
                if (mapIntent.resolveActivity(packageManager) != null) {
                    startActivity(mapIntent)
                } else {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(address)}")))
                }
            } else {
                Toast.makeText(this, "Please enter an address first", Toast.LENGTH_SHORT).show()
            }
        }

        binding.logoutBtn.setOnClickListener {
            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
            val intent = Intent(this, SplashActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        binding.exitBtn.setOnClickListener {
            finishAffinity()
            exitProcess(0)
        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun showImageZoom() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_image_zoom, null)
        val zoomImg = dialogView.findViewById<ImageView>(R.id.zoomImg)
        
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val savedUri = prefs.getString("userImageUri", "")
        if (!savedUri.isNullOrEmpty()) {
            zoomImg.setImageURI(Uri.parse(savedUri))
        } else {
            val gender = prefs.getString("userGender", "")
            if (gender == "boy") zoomImg.setImageResource(R.drawable.boy)
            else if (gender == "girl") zoomImg.setImageResource(R.drawable.girl)
            else zoomImg.setImageResource(R.drawable.restaurent)
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    private fun loadUserData() {
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        binding.nameEditText.setText(prefs.getString("userName", ""))
        binding.emailEditText.setText(prefs.getString("userEmail", ""))
        binding.phoneEditText.setText(prefs.getString("userPhone", ""))
        binding.addressEditText.setText(prefs.getString("userAddress", ""))
        
        val savedUri = prefs.getString("userImageUri", "")
        val backUri = prefs.getString("userBackUri", "")

        if (!backUri.isNullOrEmpty()) {
            Glide.with(this).load(Uri.parse(backUri)).into(binding.backImg)
        }

        if (!savedUri.isNullOrEmpty()) {
            binding.profilePic.setImageURI(Uri.parse(savedUri))
        } else {
            val gender = prefs.getString("userGender", "")
            if (gender == "boy") binding.profilePic.setImageResource(R.drawable.boy)
            else if (gender == "girl") binding.profilePic.setImageResource(R.drawable.girl)
            else binding.profilePic.setImageResource(R.drawable.plus)
        }
    }

    private fun saveUserData() {
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("userName", binding.nameEditText.text.toString())
            putString("userEmail", binding.emailEditText.text.toString())
            putString("userPhone", binding.phoneEditText.text.toString())
            putString("userAddress", binding.addressEditText.text.toString())
            apply()
        }
        Toast.makeText(this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
    }
}
