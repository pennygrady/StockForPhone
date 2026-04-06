package com.example.stockserver.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.stockserver.data.model.StockThreshold
import org.json.JSONObject

class StockPreferences(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "stock_watchlist"
        private const val KEY_WATCHLIST = "watchlist"
        private const val KEY_THRESHOLDS = "thresholds"
    }
    
    fun getWatchlist(): MutableList<String> {
        val jsonString = prefs.getString(KEY_WATCHLIST, "[]") ?: "[]"
        return try {
            val jsonArray = org.json.JSONArray(jsonString)
            val list = mutableListOf<String>()
            for (i in 0 until jsonArray.length()) {
                list.add(jsonArray.getString(i))
            }
            list
        } catch (e: Exception) {
            mutableListOf()
        }
    }
    
    fun addStock(code: String) {
        val watchlist = getWatchlist()
        if (!watchlist.contains(code)) {
            watchlist.add(code)
            saveWatchlist(watchlist)
        }
    }
    
    fun removeStock(code: String) {
        val watchlist = getWatchlist()
        watchlist.remove(code)
        saveWatchlist(watchlist)
        removeThreshold(code)
    }
    
    private fun saveWatchlist(watchlist: List<String>) {
        val jsonArray = org.json.JSONArray(watchlist)
        prefs.edit().putString(KEY_WATCHLIST, jsonArray.toString()).apply()
    }
    
    fun getThreshold(code: String): StockThreshold? {
        val thresholdsJson = prefs.getString(KEY_THRESHOLDS, "{}") ?: "{}"
        return try {
            val jsonObject = JSONObject(thresholdsJson)
            if (jsonObject.has(code)) {
                val thresholdJson = jsonObject.getJSONObject(code)
                StockThreshold(
                    code = code,
                    upperLimit = if (thresholdJson.has("upper")) thresholdJson.getDouble("upper") else null,
                    lowerLimit = if (thresholdJson.has("lower")) thresholdJson.getDouble("lower") else null
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    fun setThreshold(code: String, upperLimit: Double?, lowerLimit: Double?) {
        val thresholdsJson = prefs.getString(KEY_THRESHOLDS, "{}") ?: "{}"
        try {
            val jsonObject = JSONObject(thresholdsJson)
            val thresholdObj = JSONObject()
            upperLimit?.let { thresholdObj.put("upper", it) }
            lowerLimit?.let { thresholdObj.put("lower", it) }
            
            if (upperLimit == null && lowerLimit == null) {
                jsonObject.remove(code)
            } else {
                jsonObject.put(code, thresholdObj)
            }
            
            prefs.edit().putString(KEY_THRESHOLDS, jsonObject.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun removeThreshold(code: String) {
        setThreshold(code, null, null)
    }
    
    fun getAllThresholds(): List<StockThreshold> {
        val thresholdsJson = prefs.getString(KEY_THRESHOLDS, "{}") ?: "{}"
        return try {
            val jsonObject = JSONObject(thresholdsJson)
            val list = mutableListOf<StockThreshold>()
            val keys = jsonObject.keys()
            while (keys.hasNext()) {
                val code = keys.next()
                val threshold = getThreshold(code)
                threshold?.let { list.add(it) }
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    fun clearThresholds() {
        prefs.edit().remove(KEY_THRESHOLDS).apply()
    }
}