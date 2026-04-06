package com.example.stockserver.data.repository

import android.util.Log
import com.example.stockserver.data.api.RetrofitClient
import com.example.stockserver.data.model.Stock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StockRepository {
    
    companion object {
        private const val TAG = "StockRepository"
    }
    
    suspend fun getStockInfo(code: String): Result<Stock> = withContext(Dispatchers.IO) {
        Log.d(TAG, "[步骤1] 开始获取股票信息，输入代码: $code")
        try {
            Log.d(TAG, "[步骤2] 发送API请求: http://qt.gtimg.cn/q=$code")
            val response = RetrofitClient.stockApi.getStockPrice(code)
            Log.d(TAG, "[步骤3] 收到响应，HTTP状态码: ${response.code()}")
            
            if (response.isSuccessful) {
                val body = response.body()?.string() ?: ""
                Log.d(TAG, "[步骤4] 响应成功，原始数据: $body")
                
                val stock = parseStockData(code, body)
                Log.d(TAG, "[步骤5] 解析结果: ${if (stock != null) "成功" else "失败(null)"}")
                
                if (stock != null) {
                    Result.success(stock)
                } else {
                    Log.w(TAG, "[步骤6] 解析失败，判定为股票不存在")
                    Result.failure(Exception("股票不存在"))
                }
            } else {
                Log.e(TAG, "[步骤6] 请求失败: ${response.code()}")
                Result.failure(Exception("请求失败: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "[步骤6] 获取股票信息异常: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    private fun parseStockData(code: String, data: String): Stock? {
        Log.d(TAG, "[解析-步骤0] 响应成功，原始数据: $data")
        Log.d(TAG, "[解析-步骤1] 开始解析，查找Key: v_$code=")
        return try {
            val key = "v_$code="
            val startIndex = data.indexOf(key)
            Log.d(TAG, "[解析-步骤2] 查找Key位置: startIndex=$startIndex")
            
            if (startIndex == -1) {
                Log.w(TAG, "[解析-步骤3] 未找到Key，判定股票不存在")
                return null
            }
            
            val quoteStart = startIndex + key.length
            val start = quoteStart + 1  // 跳过开头的双引号
            val end = data.indexOf("\"", start)
            Log.d(TAG, "[解析-步骤4] 查找引号位置: quoteStart=$quoteStart, start=$start, end=$end")
            
            if (end == -1) {
                Log.w(TAG, "[解析-步骤5] 未找到结束引号")
                return null
            }
            
            val rawData = data.substring(start, end)
            Log.d(TAG, "[解析-步骤6] 提取数据: $rawData")
            
            val fields = rawData.split("~")
            Log.d(TAG, "[解析-步骤7] 分割字段数: ${fields.size}")
            
            if (fields.size < 4) {
                Log.w(TAG, "[解析-步骤8] 字段数不足4个，当前=${fields.size}")
                Log.w(TAG, "[解析-步骤8] 字段内容: $fields")
                return null
            }
            
            val name = fields[1]
            val currentPriceStr = fields[3]
            
            Log.d(TAG, "[解析-步骤9] 字段值:")
            Log.d(TAG, "  - name[1]=$name")
            Log.d(TAG, "  - code(input)=$code")
            Log.d(TAG, "  - price[3]=$currentPriceStr")
            
            val currentPrice = currentPriceStr.toDoubleOrNull()
            if (currentPrice == null) {
                Log.e(TAG, "[解析-步骤10] 股价解析失败: $currentPriceStr")
                return null
            }
            
            Log.d(TAG, "[解析-步骤11] 转换结果: price=$currentPrice")
            
            // 使用传入的完整代码（如 sz002009），而不是 API 返回的精简代码
            val stock = Stock(
                code = code,
                name = name,
                currentPrice = currentPrice
            )
            Log.d(TAG, "[解析-步骤12] 解析成功: $stock")
            stock
            
        } catch (e: Exception) {
            Log.e(TAG, "[解析-错误] 解析股票数据失败: ${e.message}")
            e.printStackTrace()
            null
        }
    }
    
    suspend fun getMultipleStockPrices(codes: List<String>): List<Stock> = withContext(Dispatchers.IO) {
        codes.mapNotNull { code ->
            getStockInfo(code).getOrNull()
        }
    }
}