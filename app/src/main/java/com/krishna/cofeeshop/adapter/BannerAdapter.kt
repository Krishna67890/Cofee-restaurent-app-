package com.krishna.cofeeshop.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.krishna.cofeeshop.databinding.ViewholderBannerBinding
import com.krishna.cofeeshop.model.Coffee

class BannerAdapter(private val items: List<Coffee>, private val onClick: (Coffee) -> Unit) :
    RecyclerView.Adapter<BannerAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderBannerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderBannerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.bannerTitle.text = item.name
        holder.binding.bannerSubtitle.text = item.description
        
        Glide.with(holder.itemView.context)
            .load(item.imagePath)
            .into(holder.binding.bannerImg)

        holder.binding.bannerBtn.setOnClickListener { onClick(item) }
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = items.size
}
