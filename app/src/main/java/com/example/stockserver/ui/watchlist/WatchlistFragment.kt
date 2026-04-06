package com.example.stockserver.ui.watchlist

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.stockserver.R
import com.example.stockserver.adapter.StockAdapter
import com.example.stockserver.data.model.Stock
import com.example.stockserver.data.model.StockThreshold
import com.example.stockserver.data.repository.StockPreferences
import com.example.stockserver.data.repository.StockRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.os.Handler
import android.os.Looper

class WatchlistFragment : Fragment() {

    companion object {
        private const val UPDATE_INTERVAL = 5000L // 5秒

        fun newInstance() = WatchlistFragment()
    }

    private lateinit var etStockCode: EditText
    private lateinit var rvStockList: RecyclerView
    private lateinit var stockAdapter: StockAdapter
    private lateinit var stockRepository: StockRepository
    private lateinit var stockPreferences: StockPreferences

    private var updateJob: Job? = null
    private val currentStocks = mutableListOf<Stock>()
    private val stockThresholds = mutableMapOf<String, StockThreshold>()
    
    // 存储触发闪烁的股票代码，10秒后自动移除
    private val flashingStocks = mutableSetOf<String>()
    private val handler = Handler(Looper.getMainLooper())
    private val flashDuration = 10000L // 10秒

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_watchlist, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        stockRepository = StockRepository()
        stockPreferences = StockPreferences(requireContext())

        etStockCode = view.findViewById(R.id.et_stock_code)
        rvStockList = view.findViewById(R.id.rv_stock_list)

        stockAdapter = StockAdapter(
            onDeleteClick = { stock -> deleteStock(stock) },
            onSettingsClick = { stock -> showThresholdDialog(stock) }
        )
        rvStockList.adapter = stockAdapter

        view.findViewById<View>(R.id.btn_add).setOnClickListener {
            val code = etStockCode.text.toString().trim()
            if (code.isNotEmpty()) {
                addStock(code)
            } else {
                Toast.makeText(context, "请输入股票代码", Toast.LENGTH_SHORT).show()
            }
        }

        // 加载保存的股票
        loadSavedStocks()
    }

    override fun onResume() {
        super.onResume()
        startPriceUpdates()
    }

    override fun onPause() {
        super.onPause()
        stopPriceUpdates()
    }

    private fun loadSavedStocks() {
        val savedCodes = stockPreferences.getWatchlist()
        if (savedCodes.isNotEmpty()) {
            lifecycleScope.launch {
                updateStockPrices(savedCodes)
            }
        }
    }

    private fun addStock(code: String) {
        lifecycleScope.launch {
            try {
                val result = stockRepository.getStockInfo(code)
                result.onSuccess { stock ->
                    stockPreferences.addStock(code)
                    currentStocks.add(stock)
                    // 按添加时间排序（新添加的在前面）
                    currentStocks.sortByDescending { it.addedTime }
                    stockAdapter.submitList(currentStocks.toList())
                    etStockCode.text.clear()
                    Toast.makeText(context, "已添加: ${stock.name}", Toast.LENGTH_SHORT).show()
                }.onFailure { error ->
                    Toast.makeText(
                        context,
                        getString(R.string.stock_not_found),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "添加失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteStock(stock: Stock) {
        stockPreferences.removeStock(stock.code)
        currentStocks.removeAll { it.code == stock.code }
        stockAdapter.submitList(currentStocks.toList())
        Toast.makeText(context, "已删除: ${stock.name}", Toast.LENGTH_SHORT).show()
    }

    private fun showThresholdDialog(stock: Stock) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_threshold, null)
        val etUpper = dialogView.findViewById<EditText>(R.id.et_upper_limit)
        val etLower = dialogView.findViewById<EditText>(R.id.et_lower_limit)

        // 加载已保存的阈值
        val existingThreshold = stockPreferences.getThreshold(stock.code)
        existingThreshold?.let {
            it.upperLimit?.let { upper -> etUpper.setText(upper.toString()) }
            it.lowerLimit?.let { lower -> etLower.setText(lower.toString()) }
        }

        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        dialogView.findViewById<View>(R.id.btn_cancel).setOnClickListener {
            // 还原设置 - 清空输入框
            etUpper.text.clear()
            etLower.text.clear()
        }

        dialogView.findViewById<View>(R.id.btn_exit).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<View>(R.id.btn_confirm).setOnClickListener {
            val upperText = etUpper.text.toString()
            val lowerText = etLower.text.toString()

            val upperLimit = if (upperText.isNotEmpty()) upperText.toDoubleOrNull() else null
            val lowerLimit = if (lowerText.isNotEmpty()) lowerText.toDoubleOrNull() else null

            stockPreferences.setThreshold(stock.code, upperLimit, lowerLimit)
            stockThresholds[stock.code] = StockThreshold(stock.code, upperLimit, lowerLimit)

            Toast.makeText(context, "设置已保存", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun startPriceUpdates() {
        updateJob?.cancel()
        updateJob = lifecycleScope.launch {
            while (true) {
                delay(UPDATE_INTERVAL)
                val codes = stockPreferences.getWatchlist()
                if (codes.isNotEmpty()) {
                    updateStockPrices(codes)
                }
            }
        }
    }

    private fun stopPriceUpdates() {
        updateJob?.cancel()
        updateJob = null
    }

    private suspend fun updateStockPrices(codes: List<String>) {
        try {
            val stocks = stockRepository.getMultipleStockPrices(codes)
            // 保持添加时间顺序
            val codeToTime = currentStocks.associateBy({ it.code }, { it.addedTime })
            val updatedStocks = stocks.map { stock ->
                stock.copy(addedTime = codeToTime[stock.code] ?: stock.addedTime)
            }.sortedByDescending { it.addedTime }

            currentStocks.clear()
            currentStocks.addAll(updatedStocks)

            activity?.runOnUiThread {
                stockAdapter.submitList(currentStocks.toList())
            }

            // 检查阈值
            checkThresholds(updatedStocks)
        } catch (e: Exception) {
            // 静默处理错误
        }
    }

    private fun checkThresholds(stocks: List<Stock>) {
        val thresholds = stockPreferences.getAllThresholds()

        for (stock in stocks) {
            val threshold = thresholds.find { it.code == stock.code } ?: continue

            val currentPrice = stock.currentPrice
            var triggered = false

            threshold.upperLimit?.let { upper ->
                if (currentPrice > upper) {
                    triggered = true
                }
            }

            threshold.lowerLimit?.let { lower ->
                if (currentPrice < lower) {
                    triggered = true
                }
            }

            // 触发后清空阈值并闪烁对应行
            if (triggered) {
                stockPreferences.removeThreshold(stock.code)
                triggerFlash(stock.code)
            }
        }
    }
    
    private fun triggerFlash(code: String) {
        flashingStocks.add(code)
        stockAdapter.setFlashingStocks(flashingStocks)
        
        // 10秒后停止闪烁
        handler.postDelayed({
            flashingStocks.remove(code)
            stockAdapter.setFlashingStocks(flashingStocks)
        }, flashDuration)
    }
}
