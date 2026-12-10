package com.example.appsalud.model

/** Un registro de salud (una medición). El id es el id del documento en Firestore. */
data class HealthRecord(
    val id: String = "",
    val pressure: Int,      // presión sistólica en mmHg
    val oxygen: Int,        // oxígeno en sangre en %
    val sugar: Int,         // azúcar en mg/dL
    val timestamp: Long = System.currentTimeMillis()
)
