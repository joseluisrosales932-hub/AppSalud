package com.example.appsalud.ui.records

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appsalud.R
import com.example.appsalud.databinding.ItemRecordBinding
import com.example.appsalud.model.HealthRecord
import com.example.appsalud.util.DateFormatter

class RecordAdapter(private val onItemClick: (HealthRecord) -> Unit) :
    ListAdapter<HealthRecord, RecordAdapter.RecordViewHolder>(Diff) {

    class RecordViewHolder(val binding: ItemRecordBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        RecordViewHolder(ItemRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        val record = getItem(position)
        val context = holder.binding.root.context
        with(holder.binding) {
            tvDate.text = DateFormatter.format(record.timestamp)
            tvPressure.text = context.getString(R.string.value_pressure, record.pressure)
            tvOxygen.text = context.getString(R.string.value_oxygen, record.oxygen)
            tvSugar.text = context.getString(R.string.value_sugar, record.sugar)
            root.setOnClickListener { onItemClick(record) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<HealthRecord>() {
        override fun areItemsTheSame(oldItem: HealthRecord, newItem: HealthRecord) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: HealthRecord, newItem: HealthRecord) = oldItem == newItem
    }
}
