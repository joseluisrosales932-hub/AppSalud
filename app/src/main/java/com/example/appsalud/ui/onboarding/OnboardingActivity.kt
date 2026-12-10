package com.example.appsalud.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.example.appsalud.util.NetworkBaseActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.appsalud.R
import com.example.appsalud.databinding.ActivityOnboardingBinding
import com.example.appsalud.model.OnboardingPage
import com.example.appsalud.ui.home.HomeActivity
import com.example.appsalud.util.PrefsManager
import com.example.appsalud.util.applySystemBarInsets
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : NetworkBaseActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    private val pages = listOf(
        OnboardingPage(R.drawable.ic_heart, R.string.ob1_title, R.string.ob1_desc, R.color.primary),
        OnboardingPage(R.drawable.ic_pulse, R.string.ob2_title, R.string.ob2_desc, R.color.pressure),
        OnboardingPage(R.drawable.ic_chart, R.string.ob3_title, R.string.ob3_desc, R.color.oxygen)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        binding.viewPager.adapter = OnboardingAdapter(pages)
        TabLayoutMediator(binding.tabDots, binding.viewPager) { _, _ -> }.attach()

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val isLast = position == pages.lastIndex
                binding.btnNext.setText(if (isLast) R.string.onboarding_start else R.string.onboarding_next)
                binding.tvSkip.visibility = if (isLast) View.INVISIBLE else View.VISIBLE
            }
        })

        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < pages.lastIndex) {
                binding.viewPager.currentItem += 1
            } else {
                finishOnboarding()
            }
        }
        binding.tvSkip.setOnClickListener { finishOnboarding() }
    }

    private fun finishOnboarding() {
        PrefsManager(this).isOnboardingDone = true
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}
