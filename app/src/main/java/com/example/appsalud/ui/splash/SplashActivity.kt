package com.example.appsalud.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.example.appsalud.util.NetworkBaseActivity
import com.example.appsalud.databinding.ActivitySplashBinding
import com.example.appsalud.ui.home.HomeActivity
import com.example.appsalud.ui.onboarding.OnboardingActivity
import com.example.appsalud.util.PrefsManager
import com.example.appsalud.util.applySystemBarInsets

/**
 * Pantalla de entrada de la app:
 *  - Primera vez  -> Onboarding
 *  - Siguientes   -> Splash screen y luego Home
 */
class SplashActivity : NetworkBaseActivity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!PrefsManager(this).isOnboardingDone) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        val binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        binding.ivLogo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(700).start()
        binding.tvName.animate().alpha(1f).setStartDelay(300).setDuration(700).start()
        binding.tvTagline.animate().alpha(1f).setStartDelay(500).setDuration(700).start()

        handler.postDelayed({
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }, SPLASH_DELAY_MS)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private companion object {
        const val SPLASH_DELAY_MS = 1800L
    }
}
