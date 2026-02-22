package com.krishna.cofeeshop

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.krishna.cofeeshop.adapter.CartAdapter
import com.krishna.cofeeshop.databinding.ActivityCartBinding
import com.krishna.cofeeshop.databinding.DialogOrderSuccessBinding
import com.krishna.cofeeshop.model.CartManager

class CartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCartBinding
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        calculateCart()

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.confirmPaymentBtn.setOnClickListener {
            if (CartManager.getItems().isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            } else {
                showSuccessDialog()
            }
        }

        binding.continueShoppingBtn.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(CartManager.getItems()) {
            calculateCart()
        }
        binding.cartRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.cartRecyclerView.adapter = adapter
    }

    private fun calculateCart() {
        val subtotal = CartManager.getTotalPrice()
        val delivery = 40.0
        val total = subtotal + delivery

        binding.subtotalTxt.text = "₹${subtotal}"
        binding.deliveryTxt.text = "₹${delivery}"
        binding.totalTxt.text = "₹${total}"
    }

    private fun showSuccessDialog() {
        val dialogBinding = DialogOrderSuccessBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setCancelable(false)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.doneBtn.setOnClickListener {
            dialog.dismiss()
            CartManager.clearCart()
            adapter.notifyDataSetChanged()
            calculateCart()

            binding.confirmPaymentBtn.visibility = View.GONE
            binding.continueShoppingBtn.visibility = View.VISIBLE

            Toast.makeText(this, "Purchase Confirmed", Toast.LENGTH_LONG).show()
        }

        dialog.show()
    }
}
