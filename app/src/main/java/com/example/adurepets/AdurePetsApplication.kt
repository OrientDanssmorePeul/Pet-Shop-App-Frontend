package com.example.adurepets

import android.app.Application
import com.stripe.android.PaymentConfiguration

class AdurePetsApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        PaymentConfiguration.init(
            applicationContext,
            "pk_test_51UGrhiE23uy21U1s8nM6Ip1UyRBhU78JYP4h4L7mniDP0RnYxoWIleNPpPUJh6LT8ff5fyTvVoFzmjA9zbpqXzCO003vYOz1Mp"
        )
    }
}