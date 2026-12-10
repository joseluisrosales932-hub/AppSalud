package com.example.appsalud.util

import android.content.Context
import android.content.Intent
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.appsalud.model.DashboardStats
import com.example.appsalud.model.HealthRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object HealthToolsHelper {

    private const val PREFS_NAME = "appsalud_extra_tools"
    private const val KEY_WATER_COUNT = "water_count"
    private const val KEY_WATER_DATE = "water_date"
    private const val KEY_LAST_BMI = "last_bmi"

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    fun getTodayWaterGlasses(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedDate = prefs.getString(KEY_WATER_DATE, "")
        if (savedDate != todayKey()) {
            prefs.edit().putString(KEY_WATER_DATE, todayKey()).putInt(KEY_WATER_COUNT, 0).apply()
            return 0
        }
        return prefs.getInt(KEY_WATER_COUNT, 0)
    }

    fun addWaterGlass(context: Context): Int {
        val current = getTodayWaterGlasses(context) + 1
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WATER_DATE, todayKey())
            .putInt(KEY_WATER_COUNT, current)
            .apply()
        return current
    }

    fun resetWaterGlasses(context: Context): Int {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WATER_DATE, todayKey())
            .putInt(KEY_WATER_COUNT, 0)
            .apply()
        return 0
    }

    fun getSavedBmiSummary(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_BMI, "Sin calcular") ?: "Sin calcular"
    }

    fun showBmiCalculatorDialog(context: Context, onCalculated: (String) -> Unit) {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(56, 28, 56, 12)
        }

        val etWeight = EditText(context).apply {
            hint = "Peso en kg (ej. 72.5)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val etHeight = EditText(context).apply {
            hint = "Estatura en metros (ej. 1.75)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        container.addView(etWeight)
        container.addView(etHeight)

        AlertDialog.Builder(context)
            .setTitle("Calculadora de IMC")
            .setMessage("Ingresa tu peso y estatura para conocer tu Índice de Masa Corporal:")
            .setView(container)
            .setPositiveButton("Calcular") { _, _ ->
                val weight = etWeight.text.toString().toFloatOrNull()
                val height = etHeight.text.toString().toFloatOrNull()
                if (weight != null && height != null && weight in 20f..350f && height in 0.8f..2.5f) {
                    val bmi = weight / (height * height)
                    val category = when {
                        bmi < 18.5f -> "Bajo peso"
                        bmi < 25.0f -> "Peso normal"
                        bmi < 30.0f -> "Sobrepeso"
                        else -> "Obesidad"
                    }
                    val summary = String.format(Locale.getDefault(), "%.1f (%s)", bmi, category)
                    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putString(KEY_LAST_BMI, summary)
                        .apply()
                    onCalculated(summary)

                    AlertDialog.Builder(context)
                        .setTitle("Resultado de IMC")
                        .setMessage("Tu IMC es: $summary\n\nRango saludable recomendado: 18.5 - 24.9")
                        .setPositiveButton("Entendido", null)
                        .show()
                } else {
                    Toast.makeText(context, "Ingresa peso (kg) y estatura (m) válidos", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    fun evaluateHealthStatus(stats: DashboardStats): String {
        if (stats.count == 0) {
            return "Agrega tus primeras mediciones para obtener una evaluación automática de tus signos vitales."
        }
        val sugarStatus = when {
            stats.avgSugar < 70 -> "Azúcar baja (< 70 mg/dL)"
            stats.avgSugar <= 110 -> "Azúcar en rango normal"
            else -> "Azúcar elevada (> 110 mg/dL)"
        }
        val pressureStatus = when {
            stats.avgPressure < 90 -> "Presión baja (< 90 mmHg)"
            stats.avgPressure <= 129 -> "Presión en rango normal"
            else -> "Presión elevada (≥ 130 mmHg)"
        }
        val oxygenStatus = when {
            stats.avgOxygen >= 95 -> "Oxigenación óptima (≥ 95%)"
            stats.avgOxygen >= 90 -> "Oxigenación moderada (90-94%)"
            else -> "Oxigenación baja (< 90%)"
        }
        return "• $sugarStatus\n• $pressureStatus\n• $oxygenStatus"
    }

    fun shareHealthReport(context: Context, records: List<HealthRecord>, stats: DashboardStats) {
        val water = getTodayWaterGlasses(context)
        val bmi = getSavedBmiSummary(context)
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        val report = buildString {
            appendLine("🩺 REPORTE MÉDICO - APP SALUD")
            appendLine("Fecha de emisión: ${sdf.format(Date())}")
            appendLine("==================================")
            appendLine("📊 PROMEDIOS GENERALES (${stats.count} registros):")
            if (stats.count > 0) {
                appendLine("• Azúcar: ${stats.avgSugar.toInt()} mg/dL")
                appendLine("• Presión sistólica: ${stats.avgPressure.toInt()} mmHg")
                appendLine("• Oxígeno en sangre: ${stats.avgOxygen.toInt()}%")
            } else {
                appendLine("• Sin registros aún")
            }
            appendLine("• Último IMC calculado: $bmi")
            appendLine("• Hidratación hoy: $water / 8 vasos")
            appendLine()
            appendLine("📋 ÚLTIMAS MEDICIONES:")
            records.take(10).forEach { r ->
                appendLine("- ${sdf.format(Date(r.timestamp))}: Presión ${r.pressure} mmHg | Oxígeno ${r.oxygen}% | Azúcar ${r.sugar} mg/dL")
            }
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Reporte de Salud - App Salud")
            putExtra(Intent.EXTRA_TEXT, report)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir reporte médico"))
    }
}