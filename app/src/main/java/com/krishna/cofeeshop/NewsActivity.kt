package com.krishna.cofeeshop

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.krishna.cofeeshop.databinding.ActivityNewsBinding
import com.krishna.cofeeshop.databinding.ViewholderNewsBinding

class NewsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNewsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener { finish() }

        val newsList = mutableListOf(
            NewsItem("Freshly roasted beans arrived today! ❤️", "Our master roasters have just finished a fresh batch of Arabica beans. Come taste the difference!"),
            NewsItem("Try our new Maharashtrian Thali! ❤️", "Authentic flavors from the heart of Maharashtra. Includes Puran Poli, Misal, and more."),
            NewsItem("Flat 10% off on your first app order! ❤️", "Welcome to the family! Use code FIRST10 on your first purchase through our mobile app."),
            NewsItem("Introducing our special Cold Coffee Blast! ❄️☕", "Beat the heat with our new signature cold brew topped with whipped cream and chocolate shavings."),
            NewsItem("Live music night this Saturday! 🎶✨", "Join us for an evening of soulful acoustic performances by local artists starting at 7 PM."),
            NewsItem("New chocolate brownies just baked! 🍫🔥", "Warm, gooey, and absolutely delicious. Our new brownies are the perfect companion for your coffee."),
            NewsItem("Healthy breakfast combos now available! 🥪🥗", "Start your day right with our protein-packed breakfast platters and fresh fruit bowls."),
            NewsItem("Weekend special: Buy 1 Get 1 Free on Cappuccino! ☕❤️", "This Saturday and Sunday, enjoy two cappuccinos for the price of one. Bring a friend!"),
            NewsItem("Now serving authentic South Indian filter coffee! 🇮🇳☕", "Experience the traditional taste of Kumbakonam degree coffee served in brass davarah."),
            NewsItem("Order online and skip the queue! 📱🚀", "Use our app to pre-order your favorite drinks and pick them up without waiting."),
            NewsItem("New cozy seating area opened upstairs! 🪑✨", "Looking for a quiet place to work or read? Our new upstairs lounge is now open."),
            NewsItem("Special student discount available! 🎓💸", "Flash your student ID and get 15% off on all beverages from Monday to Friday."),
            NewsItem("Try our spicy Misal Pav combo! 🌶️🔥", "A perfect blend of spices and crunch. Served with soft pav and a slice of lemon."),
            NewsItem("Free WiFi available for all customers! 📶💻", "Stay connected while you sip. Ask our baristas for the password today."),
            NewsItem("New summer coolers launched today! 🍹☀️", "Refreshing Mojitos, Lemonades, and Iced Teas to keep you cool all summer long."),
            NewsItem("Celebrate your birthday with us and get a free dessert! 🎂🎉", "Let us make your special day even better with a complimentary slice of cake."),
            NewsItem("Fresh sandwiches made every morning! 🥪🌅", "Choose from our wide variety of veg and non-veg club sandwiches made with fresh bread."),
            NewsItem("Evening tea snacks combo now available! ☕🍪", "Perfect bite-sized snacks to accompany your evening cup of chai or coffee."),
            NewsItem("Special family dinner packs available! 👨‍👩‍👧‍👦🍽️", "Planning a meal at home? Our family packs are designed to satisfy everyone."),
            NewsItem("Thank you for 10,000 happy customers! ❤️🙏", "We are grateful for your love and support. Many more milestones to come!")
        )

        binding.newsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.newsRecyclerView.adapter = NewsAdapter(newsList)
    }

    data class NewsItem(val title: String, val desc: String, var isLiked: Boolean = false)

    class NewsAdapter(private val news: List<NewsItem>) :
        RecyclerView.Adapter<NewsAdapter.ViewHolder>() {

        class ViewHolder(val binding: ViewholderNewsBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ViewholderNewsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = news[position]
            holder.binding.newsTitle.text = item.title
            holder.binding.newsDesc.text = item.desc
            
            updateLikeIcon(holder, item.isLiked)

            holder.binding.favBtn.setOnClickListener {
                item.isLiked = !item.isLiked
                updateLikeIcon(holder, item.isLiked)
                
                if (item.isLiked) {
                    NotificationHelper.showNotification(
                        holder.itemView.context, 
                        "News Liked! ❤️", 
                        "You've bookmarked this update: ${item.title}"
                    )
                }
            }
        }

        private fun updateLikeIcon(holder: ViewHolder, isLiked: Boolean) {
            val context = holder.itemView.context
            if (isLiked) {
                holder.binding.favBtn.setColorFilter(context.getColor(R.color.orange))
            } else {
                holder.binding.favBtn.setColorFilter(context.getColor(R.color.grey))
            }
        }

        override fun getItemCount(): Int = news.size
    }
}
