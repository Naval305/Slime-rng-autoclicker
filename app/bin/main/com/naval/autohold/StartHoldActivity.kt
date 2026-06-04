package com.naval.autohold

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper

class StartHoldActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        finish()
        Handler(Looper.getMainLooper()).postDelayed({
            HoldAccessibilityService.start()
        }, 5000)
    }
}
