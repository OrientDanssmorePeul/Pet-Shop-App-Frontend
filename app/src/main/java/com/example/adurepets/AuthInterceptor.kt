package com.example.adurepets

import android.content.Context
import android.content.Intent
import com.example.adurepets.activities.IntroductionActivity
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(context: Context): Interceptor {

    private val appContext = context.applicationContext
    private val preferences =
        context.getSharedPreferences("userToken", Context.MODE_PRIVATE)

    override fun intercept(chain: Interceptor.Chain): Response {
        val path = chain.request().url.encodedPath

        val isAuthEndpoint = path.contains("/login", ignoreCase = true) ||
                path.contains("/register", ignoreCase = true) ||
                path.contains("/signup", ignoreCase = true)

        val token = preferences.getString("userToken", null)

        val request = chain.request()
            .newBuilder()
            .apply {
                if (token != null) {
                    addHeader("Authorization", "Bearer $token")
                }
            }
            .build()

        val response = chain.proceed(request)

        if (response.code == 401 && !isAuthEndpoint) {
            preferences.edit()
                .remove("userToken")
                .apply()

            val intent = Intent(appContext, IntroductionActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            appContext.startActivity(intent)
        }
        return response
    }
}