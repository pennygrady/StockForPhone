package com.example.stockserver.data.model

data class Stock(
    val code: String,
    val name: String,
    val currentPrice: Double,
    val addedTime: Long = System.currentTimeMillis()
)