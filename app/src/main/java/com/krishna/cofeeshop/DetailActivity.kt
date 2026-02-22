package com.krishna.cofeeshop

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.krishna.cofeeshop.databinding.ActivityDetailBinding
import com.krishna.cofeeshop.model.Coffee

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var item: Coffee

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getBundle()
        setVariable()
    }

    private fun getBundle() {
        item = intent.getSerializableExtra("object") as Coffee
    }

    private fun setVariable() {
        binding.backBtn.setOnClickListener { finish() }

        Glide.with(this)
            .load(item.imagePath)
            .into(binding.pic)

        binding.titleTxt.text = item.name
        binding.descriptionTxt.text = item.description
        binding.priceTxt.text = "$" + item.price

        binding.addToCartBtn.setOnClickListener {
            // Here you would typically add to a database or a shared list
            Toast.makeText(this, "${item.name} added to cart", Toast.LENGTH_SHORT).show()
        }
    }
}
