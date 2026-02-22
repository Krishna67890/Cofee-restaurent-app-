package com.krishna.cofeeshop

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.krishna.cofeeshop.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loginBtn.setOnClickListener {
            val email = binding.emailEt.text.toString()
            val password = binding.passwordEt.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                // Clear any existing name/gender to force the setup dialog in MainActivity
                prefs.edit().apply {
                    remove("userName")
                    remove("userGender")
                    putString("userEmail", email)
                    apply()
                }
                
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        binding.demoLoginBtn.setOnClickListener {
            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            // Clear any existing name/gender to force the setup dialog in MainActivity
            prefs.edit().apply {
                remove("userName")
                remove("userGender")
                putString("userEmail", "krishna@example.com")
                apply()
            }
            
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.logoutBtn.setOnClickListener {
            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
            Toast.makeText(this, "All local data cleared.", Toast.LENGTH_SHORT).show()
            
            // Clear inputs
            binding.emailEt.text.clear()
            binding.passwordEt.text.clear()
        }

        binding.aboutUsBtn.setOnClickListener {
            startActivity(Intent(this, AboutUsActivity::class.java))
        }
    }
}
