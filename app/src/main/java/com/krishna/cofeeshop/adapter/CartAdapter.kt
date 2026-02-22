package com.krishna.cofeeshop.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.krishna.cofeeshop.databinding.ViewholderCartBinding
import com.krishna.cofeeshop.model.Coffee

class CartAdapter(private val items: List<Coffee>, private val onUpdateCart: () -> Unit) :
    RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderCartBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.titleTxt.text = item.name
        holder.binding.priceTxt.text = "₹${item.price}"

        Glide.with(holder.itemView.context)
            .load(item.imagePath)
            .into(holder.binding.pic)
    }

    override fun getItemCount(): Int = items.size
}
