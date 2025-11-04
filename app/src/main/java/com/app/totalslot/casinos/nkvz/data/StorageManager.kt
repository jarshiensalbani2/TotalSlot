package com.app.totalslot.casinos.nkvz.data

import android.content.Context
import android.content.SharedPreferences

class StorageManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_storage", Context.MODE_PRIVATE)
    
    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }
    
    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }
    
    fun saveAddress(address: String) {
        prefs.edit().putString(KEY_ADDRESS, address).apply()
    }
    
    fun getAddress(): String? {
        return prefs.getString(KEY_ADDRESS, null)
    }
    
    fun hasToken(): Boolean {
        return !getToken().isNullOrEmpty()
    }
    
    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_ADDRESS = "address"
    }
}

