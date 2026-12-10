package com.example.appsalud.ui.home

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.example.appsalud.R
import com.example.appsalud.data.RecordRepository
import com.example.appsalud.databinding.ActivityHomeBinding
import com.example.appsalud.databinding.ViewMetricCardBinding
import com.example.appsalud.model.DashboardStats
import com.example.appsalud.model.HealthRecord
import com.example.appsalud.model.RecordsSnapshot
import com.example.appsalud.ui.form.AddRecordActivity
import com.example.appsalud.ui.records.RecordListActivity
import com.example.appsalud.util.HealthToolsHelper
import com.example.appsalud.util.NetworkBaseActivity
import com.example.appsalud.util.applySystemBarInsets
import com.google.firebase.firestore.ListenerRegistration
import kotlin.math.roundToInt

/** Home: dashboard con promedios en tiempo real, estado clínico, hidratación, IMC y exportación. */
class HomeActivity : NetworkBaseActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var repository: RecordRepository
    private var registration: ListenerRegistration? = null
    private var latestRecords: List<HealthRecord> = emptyList()
    private var latestStats: DashboardStats = DashboardStats(0, 0.0, 0.0, 0.0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        repository = RecordRepository(applicationContext)

        setupCard(binding.cardSugar, R.drawable.ic_sugar, R.string.metric_sugar, R.string.unit_sugar, R.color.sugar)
        setupCard(binding.cardPressure, R.drawable.ic_pulse, R.string.metric_pressure, R.string.unit_pressure, R.color.pressure)
        setupCard(binding.cardOxygen, R.drawable.ic_drop, R.string.metric_oxygen, R.string.unit_oxygen, R.color.oxygen)

        setupExtraHealthTools()

        binding.btnViewAll.setOnClickListener {
            startActivity(Intent(this, RecordListActivity::class.java))
        }
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddRecordActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        startListeningRecords()
    }

    override fun onStop() {
        registration?.remove()
        registration = null
        super.onStop()
    }

    override fun onNetworkRefreshRequested() {
        // Reinicia el listener de Firestore y actualiza la pantalla al presionar "Actualizar"
        registration?.remove()
        registration = null
        startListeningRecords()
        updateWaterLabel(HealthToolsHelper.getTodayWaterGlasses(this))
        binding.tvBmiResult.text = HealthToolsHelper.getSavedBmiSummary(this)
        Toast.makeText(this, R.string.data_refreshed, Toast.LENGTH_SHORT).show()
    }

    private fun startListeningRecords() {
        registration = repository.listen { snapshot -> render(snapshot) }
    }

    private fun setupExtraHealthTools() {
        updateWaterLabel(HealthToolsHelper.getTodayWaterGlasses(this))
        binding.tvBmiResult.text = HealthToolsHelper.getSavedBmiSummary(this)

        binding.btnAddWater.setOnClickListener {
            val glasses = HealthToolsHelper.addWaterGlass(this)
            updateWaterLabel(glasses)
            if (glasses == 8) {
                Toast.makeText(this, "¡Meta diaria de 8 vasos alcanzada!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnResetWater.setOnClickListener {
            val glasses = HealthToolsHelper.resetWaterGlasses(this)
            updateWaterLabel(glasses)
        }

        binding.btnCalculateBmi.setOnClickListener {
            HealthToolsHelper.showBmiCalculatorDialog(this) { summary ->
                binding.tvBmiResult.text = summary
            }
        }

        binding.btnShareReport.setOnClickListener {
            HealthToolsHelper.shareHealthReport(this, latestRecords, latestStats)
        }
    }

    private fun updateWaterLabel(glasses: Int) {
        binding.tvWaterProgress.text = getString(R.string.water_progress_format, glasses)
    }

    private fun setupCard(
        card: ViewMetricCardBinding,
        @DrawableRes icon: Int,
        @StringRes label: Int,
        @StringRes unit: Int,
        @ColorRes color: Int
    ) {
        card.ivIcon.setImageResource(icon)
        card.ivIcon.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, color))
        card.tvLabel.setText(label)
        card.tvUnit.setText(unit)
    }

    private fun render(snapshot: RecordsSnapshot) {
        latestRecords = snapshot.records
        val stats = DashboardStats.from(snapshot.records)
        latestStats = stats
        val empty = stats.count == 0
        binding.cardSugar.tvValue.text = if (empty) "--" else stats.avgSugar.roundToInt().toString()
        binding.cardPressure.tvValue.text = if (empty) "--" else stats.avgPressure.roundToInt().toString()
        binding.cardOxygen.tvValue.text = if (empty) "--" else stats.avgOxygen.roundToInt().toString()
        binding.tvCount.text = resources.getQuantityString(R.plurals.records_count, stats.count, stats.count)
        binding.tvSync.setText(if (snapshot.isSynced) R.string.sync_ok else R.string.sync_offline)
        binding.tvHealthStatus.text = HealthToolsHelper.evaluateHealthStatus(stats)
    }
}
