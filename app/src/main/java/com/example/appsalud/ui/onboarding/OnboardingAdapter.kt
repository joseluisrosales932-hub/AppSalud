package com.example.appsalud.ui.onboarding

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.appsalud.databinding.ItemOnboardingBinding
import com.example.appsalud.model.OnboardingPage

class OnboardingAdapter(private val pages: List<OnboardingPage>) :
    RecyclerView.Adapter<OnboardingAdapter.PageViewHolder>() {

    class PageViewHolder(val binding: ItemOnboardingBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder =
        PageViewHolder(ItemOnboardingBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        val page = pages[position]
        with(holder.binding) {
            ivIcon.setImageResource(page.icon)
            ivIcon.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(root.context, page.color))
            tvTitle.setText(page.title)
            tvDescription.setText(page.description)
        }
    }

    override fun getItemCount() = pages.size
}
