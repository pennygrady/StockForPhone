package com.example.stockserver.data.model

data class StockThreshold(
    val code: String,
    var upperLimit: Double? = null,
    var lowerLimit: Double? = null
)