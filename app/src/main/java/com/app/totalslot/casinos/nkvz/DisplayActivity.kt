package com.app.totalslot.casinos.nkvz

import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.app.totalslot.casinos.nkvz.data.StorageManager
import com.app.totalslot.casinos.nkvz.ui.screens.DisplayScreen
import com.app.totalslot.casinos.nkvz.ui.theme.TotalSlotTheme

class DisplayActivity : ComponentActivity() {
    
    private var contentView: WebView? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        hideSystemUI()
        
        val storage = StorageManager(this)
        val address = storage.getAddress() ?: ""
        
        setContent {
            TotalSlotTheme {
                BackHandler {
                    if (contentView?.canGoBack() == true) {
                        contentView?.goBack()
                    }
                }
                
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    DisplayScreen(
                        address = address,
                        onWebViewCreated = { view ->
                            contentView = view
                        }
                    )
                }
            }
        }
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

