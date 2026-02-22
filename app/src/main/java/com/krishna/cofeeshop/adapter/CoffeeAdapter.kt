package com.krishna.cofeeshop.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.krishna.cofeeshop.DetailActivity
import com.krishna.cofeeshop.NotificationHelper
import com.krishna.cofeeshop.R
import com.krishna.cofeeshop.databinding.ViewholderCoffeeBinding
import com.krishna.cofeeshop.model.CartManager
import com.krishna.cofeeshop.model.Coffee

class CoffeeAdapter(private val items: List<Coffee>, private val onUpdateCart: () -> Unit) :
    RecyclerView.Adapter<CoffeeAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderCoffeeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderCoffeeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.titleTxt.text = item.name
        holder.binding.subtitleTxt.text = item.description
        holder.binding.priceTxt.text = "₹${item.price}"

        Glide.with(holder.itemView.context)
            .load(item.imagePath)
            .placeholder(R.drawable.restaurent)
            .error(R.drawable.restaurent)
            .into(holder.binding.pic)

        // Initial love icon state
        updateLikeIcon(holder, item.isLiked)

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetailActivity::class.java)
            intent.putExtra("object", item)
            holder.itemView.context.startActivity(intent)
        }

        holder.binding.addBtn.setOnClickListener {
            CartManager.addItem(item)
            onUpdateCart()
            NotificationHelper.showNotification(
                holder.itemView.context, 
                "Added to Cart! 🛒", 
                "${item.name} has been added to your cart."
            )
        }

        holder.binding.favBtn.setOnClickListener {
            item.isLiked = !item.isLiked
            updateLikeIcon(holder, item.isLiked)
            
            if (item.isLiked) {
                NotificationHelper.showNotification(
                    holder.itemView.context, 
                    "Liked! ❤️", 
                    "You've added ${item.name} to your favorites."
                )
            }
        }
    }

    private fun updateLikeIcon(holder: ViewHolder, isLiked: Boolean) {
        val context = holder.itemView.context
        if (isLiked) {
            holder.binding.favBtn.setImageResource(R.drawable.favorite_white)
            holder.binding.favBtn.setColorFilter(context.getColor(R.color.orange))
        } else {
            holder.binding.favBtn.setImageResource(R.drawable.favorite_white)
            holder.binding.favBtn.setColorFilter(context.getColor(R.color.grey))
        }
    }

    override fun getItemCount(): Int = items.size
}
