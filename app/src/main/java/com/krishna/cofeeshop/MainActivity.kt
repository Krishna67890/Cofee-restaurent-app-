package com.krishna.cofeeshop

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.GravityCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.imageview.ShapeableImageView
import com.krishna.cofeeshop.adapter.BannerAdapter
import com.krishna.cofeeshop.adapter.CoffeeAdapter
import com.krishna.cofeeshop.databinding.ActivityMainBinding
import com.krishna.cofeeshop.model.CartManager
import com.krishna.cofeeshop.model.Coffee
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val allItems = mutableListOf<Coffee>()
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var bannerRunnable: Runnable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        NotificationHelper.createNotificationChannel(this)
        requestNotificationPermission()

        initData()
        checkUserFirstTime()
        loadProfileImage()
        showGreetingAndCelebration()
        setupBanners()
        setupCategories()
        setupSearch()
        setupBottomNavigation()
        setupDrawerNavigation()
        fetchLocation()
        updateCartBadge()
        setupNewsTicker()
        updateDrawerHeader()
        
        binding.menuBtn.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.END)
        }

        binding.cartBtn.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }

        binding.profileImg.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        displayItemsByTime()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1002)
            }
        }
    }

    private fun checkUserFirstTime() {
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val name = prefs.getString("userName", "")
        if (name.isNullOrEmpty()) {
            showGenderSelectionDialog()
        } else {
            binding.userNameTxt.text = name
        }
    }

    private fun loadProfileImage() {
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val gender = prefs.getString("userGender", "")
        val savedUri = prefs.getString("userImageUri", "")

        if (!savedUri.isNullOrEmpty()) {
            binding.profileImg.setImageURI(Uri.parse(savedUri))
        } else if (gender == "boy") {
            binding.profileImg.setImageResource(R.drawable.boy)
        } else if (gender == "girl") {
            binding.profileImg.setImageResource(R.drawable.girl)
        } else {
            binding.profileImg.setImageResource(R.drawable.plus)
        }
    }

    private fun setupDrawerNavigation() {
        binding.navigationView.setNavigationItemSelectedListener { item ->
            val category = when (item.itemId) {
                R.id.nav_home -> "All"
                R.id.nav_veg -> "Veg"
                R.id.nav_non_veg -> "Non-Veg"
                R.id.nav_soup -> "Soup"
                R.id.nav_coffee -> "Coffee"
                R.id.nav_chai -> "Chai"
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    null
                }
                else -> null
            }

            category?.let { cat ->
                if (cat == "All") {
                    displayItemsByTime()
                    selectCategoryTab("All")
                } else {
                    selectCategoryTab(cat)
                    val filterCategory = if (cat == "Vegetarian") "Veg" else cat
                    val filtered = allItems.filter { it.category == filterCategory }
                    updateRecyclerView(filtered)
                }
            }
            binding.drawerLayout.closeDrawer(GravityCompat.END)
            true
        }
    }

    private fun updateDrawerHeader() {
        val headerView = binding.navigationView.getHeaderView(0)
        val navProfileImg = headerView.findViewById<ShapeableImageView>(R.id.nav_profile_img)
        val navUserName = headerView.findViewById<TextView>(R.id.nav_user_name)
        val navUserEmail = headerView.findViewById<TextView>(R.id.nav_user_email)

        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        navUserName.text = prefs.getString("userName", "Krishna")
        navUserEmail.text = prefs.getString("userEmail", "krishna@example.com")

        val gender = prefs.getString("userGender", "")
        val savedUri = prefs.getString("userImageUri", "")

        if (!savedUri.isNullOrEmpty()) {
            navProfileImg.setImageURI(Uri.parse(savedUri))
        } else if (gender == "boy") {
            navProfileImg.setImageResource(R.drawable.boy)
        } else if (gender == "girl") {
            navProfileImg.setImageResource(R.drawable.girl)
        }

        navProfileImg.setOnClickListener {
            showImageZoom()
        }
    }

    private fun showImageZoom() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_image_zoom, null)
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

    private fun selectCategoryTab(category: String) {
        val categoryContainer = binding.categoryContainer
        for (i in 0 until categoryContainer.childCount) {
            val tv = categoryContainer.getChildAt(i) as TextView
            if (tv.text.toString() == category) {
                for (j in 0 until categoryContainer.childCount) {
                    val child = categoryContainer.getChildAt(j) as TextView
                    child.setBackgroundResource(R.drawable.white_bg)
                    child.setTextColor(getColor(R.color.grey))
                }
                tv.setBackgroundResource(R.drawable.brown_full_corner_bg)
                tv.setTextColor(getColor(R.color.white))
                
                if (category == "All") displayItemsByTime()
                else {
                    val filterCategory = if (category == "Vegetarian") "Veg" else category
                    updateRecyclerView(allItems.filter { it.category == filterCategory })
                }
                break
            }
        }
    }

    private fun showGenderSelectionDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_gender_selection, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        val layoutBoy = dialogView.findViewById<LinearLayout>(R.id.layoutBoy)
        val layoutGirl = dialogView.findViewById<LinearLayout>(R.id.layoutGirl)
        val imgBoy = dialogView.findViewById<ShapeableImageView>(R.id.imgBoy)
        val imgGirl = dialogView.findViewById<ShapeableImageView>(R.id.imgGirl)
        val submitBtn = dialogView.findViewById<TextView>(R.id.submitBtn)
        val nameInput = dialogView.findViewById<EditText>(R.id.nameInput)
        val genderLayout = dialogView.findViewById<LinearLayout>(R.id.genderSelectionLayout)
        val dialogTitle = dialogView.findViewById<TextView>(R.id.dialogTitle)
        val dialogSubtitle = dialogView.findViewById<TextView>(R.id.dialogSubtitle)

        var selectedGender = ""

        layoutBoy.setOnClickListener {
            selectedGender = "boy"
            imgBoy.strokeWidth = resources.getDimension(R.dimen._2dp)
            imgGirl.strokeWidth = 0f
            layoutBoy.setBackgroundResource(R.drawable.brown_full_corner_bg)
            layoutGirl.setBackgroundResource(R.drawable.white_bg)
        }

        layoutGirl.setOnClickListener {
            selectedGender = "girl"
            imgGirl.strokeWidth = resources.getDimension(R.dimen._2dp)
            imgBoy.strokeWidth = 0f
            layoutGirl.setBackgroundResource(R.drawable.brown_full_corner_bg)
            layoutBoy.setBackgroundResource(R.drawable.white_bg)
        }

        submitBtn.setOnClickListener {
            if (genderLayout.visibility == View.VISIBLE) {
                if (selectedGender.isNotEmpty()) {
                    genderLayout.visibility = View.GONE
                    nameInput.visibility = View.VISIBLE
                    dialogTitle.text = "What's your name?"
                    dialogSubtitle.text = "Tell us how to call you"
                    submitBtn.text = "Submit"
                }
            } else {
                val name = nameInput.text.toString()
                if (name.isNotEmpty()) {
                    val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                    prefs.edit().apply {
                        putString("userGender", selectedGender)
                        putString("userName", name)
                        apply()
                    }
                    binding.userNameTxt.text = name
                    loadProfileImage()
                    updateDrawerHeader()
                    dialog.dismiss()
                }
            }
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
        loadProfileImage()
        updateDrawerHeader()
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        binding.userNameTxt.text = prefs.getString("userName", "Krishna")
    }

    private fun updateCartBadge() {
        val count = CartManager.getCount()
        if (count > 0) {
            binding.cartBadgeTxt.visibility = View.VISIBLE
            binding.cartBadgeTxt.text = count.toString()
        } else {
            binding.cartBadgeTxt.visibility = View.GONE
        }
    }

    private fun initData() {
        allItems.clear()
        
        // --- COFFEE ---
        val coffeeData = listOf(
            "Espresso" to "https://images.unsplash.com/photo-1510591509098-f4fdc6d0ff04?w=500",
            "Latte" to "https://images.unsplash.com/photo-1536441585740-2d7593256a30?w=500",
            "Cappuccino" to "https://images.unsplash.com/photo-1534778101976-62847782c213?w=500",
            "Mocha" to "https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=500",
            "Americano" to "https://images.unsplash.com/photo-1551033406-611cf9a28f67?w=500",
            "Flat White" to "https://images.unsplash.com/photo-1577968897966-3d4325b36b61?w=500",
            "Cold Brew" to "https://images.unsplash.com/photo-1517701604599-bb29b565090c?w=500",
            "Iced Latte" to "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=500",
            "Caramel Macchiato" to "https://images.unsplash.com/photo-1485808191679-5f86510681a2?w=500",
            "Affogato" to "https://images.unsplash.com/photo-1594631252845-29fc458695d1?w=500"
        )
        coffeeData.forEachIndexed { i, (name, url) ->
            allItems.add(Coffee("C$i", name, "Premium roasted coffee.", 120.0 + (i * 10), 4.5, url, "Coffee"))
        }

        // --- CHAI ---
        val chaiData = listOf(
            "Masala Chai" to "https://images.unsplash.com/photo-1594631252845-29fc458695d1?w=500",
            "Ginger Tea" to "https://images.unsplash.com/photo-1544787210-22bb60707302?w=500",
            "Green Tea" to "https://images.unsplash.com/photo-1564890369478-c89ca6d9cde9?w=500",
            "Lemon Tea" to "https://images.unsplash.com/photo-1558160074-4d7d8bdf4256?w=500",
            "Adrak Chai" to "https://images.unsplash.com/photo-1594631252845-29fc458695d1?w=500",
            "Kashmiri Kahwa" to "https://images.unsplash.com/photo-1544787210-22bb60707302?w=500",
            "Jasmine Tea" to "https://images.unsplash.com/photo-1564890369478-c89ca6d9cde9?w=500"
        )
        chaiData.forEachIndexed { i, (name, url) ->
            allItems.add(Coffee("T$i", name, "Fresh indian tea.", 40.0 + (i * 5), 4.4, url, "Chai"))
        }

        // --- SOUP ---
        val soupData = listOf(
            "Tomato Soup" to "https://images.unsplash.com/photo-1547592115-f9d6c7028976?w=500",
            "Mushroom Soup" to "https://images.unsplash.com/photo-1547592166-73ac457080c2?w=500",
            "Sweet Corn Soup" to "https://images.unsplash.com/photo-1547592115-f9d6c7028976?w=500",
            "Hot & Sour Soup" to "https://images.unsplash.com/photo-1547592166-73ac457080c2?w=500",
            "Manchow Soup" to "https://images.unsplash.com/photo-1547592115-f9d6c7028976?w=500"
        )
        soupData.forEachIndexed { i, (name, url) ->
            allItems.add(Coffee("S$i", name, "Warm and healthy soup.", 90.0 + (i * 10), 4.3, url, "Soup"))
        }

        // --- VEG ---
        val vegData = listOf(
            "Paneer Tikka" to "https://images.unsplash.com/photo-1567188040759-fb8a883dc6d8?w=500",
            "Veg Thali" to "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500",
            "Dal Tadka" to "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500",
            "Veg Pulao" to "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500",
            "Malai Kofta" to "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500",
            "Aloo Gobi" to "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500",
            "Paneer Butter Masala" to "https://images.unsplash.com/photo-1567188040759-fb8a883dc6d8?w=500",
            "Baingan Bharta" to "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500",
            "Mix Veg" to "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500"
        )
        vegData.forEachIndexed { i, (name, url) ->
            allItems.add(Coffee("V$i", name, "Delicious veg feast.", 180.0 + (i * 10), 4.5, url, "Veg"))
        }

        // --- NON-VEG ---
        val nonVegData = listOf(
            "Chicken Biryani" to "https://images.unsplash.com/photo-1563379091339-03b21bc4a4f8?w=500",
            "Butter Chicken" to "https://images.unsplash.com/photo-1603894584714-72dc18686084?w=500",
            "Mutton Curry" to "https://images.unsplash.com/photo-1544124499-58912cbddaad?w=500",
            "Fish Fry" to "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=500",
            "Chicken Tikka" to "https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?w=500",
            "Mutton Biryani" to "https://images.unsplash.com/photo-1563379091339-03b21bc4a4f8?w=500",
            "Prawn Curry" to "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=500"
        )
        nonVegData.forEachIndexed { i, (name, url) ->
            allItems.add(Coffee("NV$i", name, "Succulent non-veg items.", 250.0 + (i * 20), 4.6, url, "Non-Veg"))
        }

        // --- DESSERTS ---
        val dessertData = listOf(
            "Chocolate Cake" to "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=500",
            "Ice Cream" to "https://images.unsplash.com/photo-1497034825429-c343d7c6a68f?w=500",
            "Gulab Jamun" to "https://images.unsplash.com/photo-1589119908995-c6837fa14848?w=500",
            "Rasmalai" to "https://images.unsplash.com/photo-1589119908995-c6837fa14848?w=500",
            "Brownie" to "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=500",
            "Red Velvet Cake" to "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=500",
            "Cheese Cake" to "https://images.unsplash.com/photo-1497034825429-c343d7c6a68f?w=500"
        )
        dessertData.forEachIndexed { i, (name, url) ->
            allItems.add(Coffee("D$i", name, "Sweet tooth treats.", 100.0 + (i * 15), 4.8, url, "Desserts"))
        }

        // --- CHINESE ---
        val chineseData = listOf(
            "Noodles" to "https://images.unsplash.com/photo-1585032226651-759b368d7246?w=500",
            "Manchurian" to "https://images.unsplash.com/photo-1623341214825-9f4f963727da?w=500",
            "Spring Rolls" to "https://images.unsplash.com/photo-1544333346-646700548174?w=500",
            "Fried Rice" to "https://images.unsplash.com/photo-1512058560366-cd2429598bc3?w=500",
            "Chilli Chicken" to "https://images.unsplash.com/photo-1585032226651-759b368d7246?w=500"
        )
        chineseData.forEachIndexed { i, (name, url) ->
            allItems.add(Coffee("CH$i", name, "Zesty chinese delight.", 150.0 + (i * 10), 4.4, url, "Chinese"))
        }

        // --- THALI ---
        val thaliData = listOf(
            "Premium Thali" to "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500",
            "South Thali" to "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500",
            "Punjabi Thali" to "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500",
            "Maharashtrian Thali" to "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500",
            "Gujarati Thali" to "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500"
        )
        thaliData.forEachIndexed { i, (name, url) ->
            allItems.add(Coffee("TH$i", name, "Complete indian thali.", 220.0 + (i * 10), 4.7, url, "Thali"))
        }
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener { text ->
            val query = text.toString().lowercase()
            val filtered = allItems.filter { it.name.lowercase().contains(query) || it.category.lowercase().contains(query) }
            updateRecyclerView(filtered)
        }
    }

    private fun setupCategories() {
        val container = binding.categoryContainer
        for (i in 0 until container.childCount) {
            val tv = container.getChildAt(i) as TextView
            tv.setOnClickListener {
                for (j in 0 until container.childCount) {
                    val child = container.getChildAt(j) as TextView
                    child.setBackgroundResource(R.drawable.white_bg)
                    child.setTextColor(getColor(R.color.grey))
                }
                tv.setBackgroundResource(R.drawable.brown_full_corner_bg)
                tv.setTextColor(getColor(R.color.white))

                val category = tv.text.toString()
                if (category == "All") displayItemsByTime()
                else {
                    val filterCategory = if (category == "Vegetarian") "Veg" else category
                    updateRecyclerView(allItems.filter { it.category == filterCategory })
                }
            }
        }
    }

    private fun setupBanners() {
        val bannerItems = allItems.shuffled().take(10)
        val adapter = BannerAdapter(bannerItems) { coffee ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("object", coffee)
            startActivity(intent)
        }
        binding.bannerViewPager.adapter = adapter
        
        bannerRunnable = Runnable {
            if (binding.bannerViewPager.adapter != null && (binding.bannerViewPager.adapter?.itemCount ?: 0) > 0) {
                var current = binding.bannerViewPager.currentItem
                current++
                if (current >= (binding.bannerViewPager.adapter?.itemCount ?: 10)) current = 0
                binding.bannerViewPager.currentItem = current
            }
            handler.postDelayed(bannerRunnable, 3000)
        }
        handler.postDelayed(bannerRunnable, 3000)
    }

    private fun updateRecyclerView(items: List<Coffee>) {
        binding.coffeeRecyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.coffeeRecyclerView.adapter = CoffeeAdapter(items) {
            updateCartBadge()
        }
    }

    private fun displayItemsByTime() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val filtered = when {
            hour < 11 -> allItems.filter { it.category == "Coffee" || it.category == "Chai" }
            hour < 16 -> allItems.filter { it.category == "Veg" || it.category == "Soup" || it.category == "Thali" }
            else -> allItems.filter { it.category == "Non-Veg" || it.category == "Veg" || it.category == "Chinese" }
        }
        updateRecyclerView(filtered.shuffled())
    }

    private fun setupNewsTicker() {
        val news = listOf(
            "Free delivery on orders above ₹500! ❤️",
            "New Desserts added! Try our Chocolate Cake. ❤️",
            "Special 20% off on all Coffee today. ❤️",
            "Fresh Masala Chai available now. ❤️",
            "Healthy Soup options for your lunch. ❤️",
            "Try our authentic Chinese and Thali! ❤️",
            "New dishes added! Explore our menu now. ❤️",
            "Exciting offers on Non-Veg platters! ❤️"
        )
        binding.welcomeTxt.isSelected = true
        val tickerHandler = Handler(Looper.getMainLooper())
        tickerHandler.post(object : Runnable {
            override fun run() {
                val nextNews = news[Random.nextInt(news.size)]
                binding.welcomeTxt.text = nextNews
                NotificationHelper.showNotification(this@MainActivity, "Coffee Shop Update ❤️", nextNews)
                tickerHandler.postDelayed(this, 120000) // Every 2 minutes
            }
        })
    }

    private fun showGreetingAndCelebration() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good Morning! ☀️"
            hour < 17 -> "Good Afternoon! 🌤\ufe0f"
            else -> "Good Evening! \ud83c\udf19"
        }
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_greeting, null)
        dialogView.findViewById<TextView>(R.id.greetingTitle).text = greeting
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialogView.postDelayed({ dialog.dismiss() }, 3000)
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.explore -> {
                    displayItemsByTime()
                    true
                }
                R.id.menu_cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    true
                }
                R.id.news_tab -> {
                    startActivity(Intent(this, NewsActivity::class.java))
                    true
                }
                R.id.profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun fetchLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
        } else {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val geocoder = Geocoder(this, Locale.getDefault())
                    try {
                        val addresses = geocoder.getFromLocation(it.latitude, it.longitude, 1)
                    } catch (e: Exception) { e.printStackTrace() }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(bannerRunnable)
    }
}
