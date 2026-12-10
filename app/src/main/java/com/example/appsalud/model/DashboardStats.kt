package com.example.appsalud.model

/** Promedios que se muestran en el dashboard del Home. */
data class DashboardStats(
    val count: Int,
    val avgPressure: Double,
    val avgOxygen: Double,
    val avgSugar: Double
) {
    companion object {
        fun from(records: List<HealthRecord>): DashboardStats =
            if (records.isEmpty()) {
                DashboardStats(0, 0.0, 0.0, 0.0)
            } else {
                DashboardStats(
                    count = records.size,
                    avgPressure = records.map { it.pressure }.average(),
                    avgOxygen = records.map { it.oxygen }.average(),
                    avgSugar = records.map { it.sugar }.average()
                )
            }
    }
}
