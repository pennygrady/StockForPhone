package com.example.stockserver.data.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface StockApi {
    
    @GET("q")
    suspend fun getStockPrice(@Query("q") code: String): Response<ResponseBody>
}