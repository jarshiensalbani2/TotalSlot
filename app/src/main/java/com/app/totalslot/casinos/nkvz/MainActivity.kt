package com.app.totalslot.casinos.nkvz

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.app.totalslot.casinos.nkvz.data.ServerRepository
import com.app.totalslot.casinos.nkvz.data.StorageManager
import com.app.totalslot.casinos.nkvz.data.SystemInfoProvider
import com.app.totalslot.casinos.nkvz.navigation.AppNavigation
import com.app.totalslot.casinos.nkvz.ui.theme.TotalSlotTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    
    private lateinit var storage: StorageManager
    private lateinit var systemInfo: SystemInfoProvider
    private lateinit var serverRepo: ServerRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        hideSystemUI()
        
        storage = StorageManager(this)
        systemInfo = SystemInfoProvider(this)
        serverRepo = ServerRepository()
        
        if (storage.hasToken()) {
            openDisplayScreen()
        } else {
            checkServer()
        }
        
        setContent {
            TotalSlotTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AppNavigation()
                }
            }
        }
    }
    
    private fun checkServer() {
        lifecycleScope.launch {
            val query = systemInfo.buildServerQuery()
            val result = serverRepo.fetchData(query)
            
            result.onSuccess { response ->
                val (token, address) = serverRepo.parseResponse(response)
                if (token != null && address != null) {
                    storage.saveToken(token)
                    storage.saveAddress(address)
                    openDisplayScreen()
                }
            }
        }
    }
    
    private fun openDisplayScreen() {
        val intent = Intent(this, DisplayActivity::class.java)
        startActivity(intent)
        finish()
    }
    
    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController?.apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
    
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
}