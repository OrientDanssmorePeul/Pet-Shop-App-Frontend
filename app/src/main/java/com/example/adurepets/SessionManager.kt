package com.example.adurepets

import android.content.Context
import androidx.core.content.edit

class SessionManager(context: Context) {
    private val preferences = context.getSharedPreferences("userToken", Context.MODE_PRIVATE)
    fun saveUserToken(token: String) {
        preferences.edit {
            putString("userToken", token)
            putString("accountType", "USER")
        }
    }
    fun saveSellerToken(token: String) {
        preferences.edit {
            putString("userToken", token)
            putString("accountType", "SELLER")
        }
    }

    fun getToken(): String? {
        return preferences.getString("userToken", null)
    }

    fun getAccountType(): String? {
        return preferences.getString("accountType", null)
    }
    fun isUser(): Boolean {
        return getAccountType() == "USER"
    }

    fun isSeller(): Boolean {
        return getAccountType() == "SELLER"
    }

    fun clearToken() {
        preferences.edit {
            remove("userToken")
            remove("accountType")
        }
    }
}