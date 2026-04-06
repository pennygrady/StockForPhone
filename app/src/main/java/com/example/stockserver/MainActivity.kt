package com.example.stockserver

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.stockserver.ui.settings.SettingsFragment
import com.example.stockserver.ui.watchlist.WatchlistFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNavigation = findViewById(R.id.bottom_navigation)
        
        setupBottomNavigation()
        
        // 默认显示自选页面
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, WatchlistFragment.newInstance())
                .commit()
            bottomNavigation.selectedItemId = R.id.navigation_watchlist
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_watchlist -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, WatchlistFragment.newInstance())
                        .commit()
                    true
                }
                R.id.navigation_settings -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, SettingsFragment.newInstance())
                        .commit()
                    true
                }
                else -> false
            }
        }
    }
}