package com.app.totalslot.casinos.nkvz.ui.screens

import android.graphics.Bitmap
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import com.app.totalslot.casinos.nkvz.ui.theme.ElectricBlue

@Composable
fun DisplayScreen(
    address: String,
    onWebViewCreated: (WebView) -> Unit = {}
) {
    var isLoading by remember { mutableStateOf(true) }
    var hasLoadedOnce by remember { mutableStateOf(false) }
    
    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, pageAddress: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, pageAddress, favicon)
                            if (!hasLoadedOnce) {
                                isLoading = true
                            }
                        }
                        
                        override fun onPageFinished(view: WebView?, pageAddress: String?) {
                            super.onPageFinished(view, pageAddress)
                            if (!hasLoadedOnce) {
                                hasLoadedOnce = true
                                isLoading = false
                            }
                        }
                    }
                    
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        setSupportZoom(true)
                        builtInZoomControls = false
                    }
                    
                    loadUrl(address)
                    onWebViewCreated(this)
                }
            }
        )
        
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = ElectricBlue
                )
            }
        }
    }
}

