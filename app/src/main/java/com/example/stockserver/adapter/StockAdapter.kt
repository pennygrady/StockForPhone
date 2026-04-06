package com.example.stockserver.adapter

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.stockserver.R
import com.example.stockserver.data.model.Stock

class StockAdapter(
    private val onDeleteClick: (Stock) -> Unit,
    private val onSettingsClick: (Stock) -> Unit
) : RecyclerView.Adapter<StockAdapter.StockViewHolder>() {

    private var stockList: List<Stock> = emptyList()
    private val flashingStocks = mutableSetOf<String>()
    private val animators = mutableMapOf<String, ObjectAnimator>()

    fun submitList(list: List<Stock>) {
        stockList = list
        notifyDataSetChanged()
    }
    
    fun setFlashingStocks(codes: Set<String>) {
        // 停止之前的动画
        animators.values.forEach { it.cancel() }
        animators.clear()
        
        flashingStocks.clear()
        flashingStocks.addAll(codes)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_stock, parent, false)
        return StockViewHolder(view)
    }

    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
        holder.bind(stockList[position])
    }

    override fun getItemCount(): Int = stockList.size

    inner class StockViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView as CardView
        private val tvCode: TextView = itemView.findViewById(R.id.tv_stock_code)
        private val tvName: TextView = itemView.findViewById(R.id.tv_stock_name)
        private val tvPrice: TextView = itemView.findViewById(R.id.tv_stock_price)
        private val btnDelete: Button = itemView.findViewById(R.id.btn_delete)
        private val btnSettings: Button = itemView.findViewById(R.id.btn_settings)

        fun bind(stock: Stock) {
            tvCode.text = stock.code
            tvName.text = stock.name
            tvPrice.text = "%.2f".format(stock.currentPrice)

            btnDelete.setOnClickListener { onDeleteClick(stock) }
            btnSettings.setOnClickListener { onSettingsClick(stock) }
            
            // 处理闪烁动画
            val existingAnimator = animators[stock.code]
            existingAnimator?.cancel()
            
            if (flashingStocks.contains(stock.code)) {
                startFlashAnimation(stock.code)
            } else {
                // 恢复默认背景
                cardView.setCardBackgroundColor(cardView.context.getColor(android.R.color.white))
            }
        }
        
        private fun startFlashAnimation(code: String) {
            val animator = ObjectAnimator.ofFloat(cardView, View.ALPHA, 1f, 0.3f, 1f)
            animator.apply {
                duration = 800
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.RESTART
                start()
            }
            animators[code] = animator
        }
    }
}