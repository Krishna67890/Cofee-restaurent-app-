package com.krishna.cofeeshop.model

import java.io.Serializable

data class Coffee(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val rating: Double = 0.0,
    val imagePath: String = "",
    val category: String = "",
    var isLiked: Boolean = false,
    val reviews: List<String> = emptyList()
) : Serializable
