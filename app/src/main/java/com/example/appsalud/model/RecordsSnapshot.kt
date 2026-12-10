package com.example.appsalud.model

/** Lista de registros + si ya está sincronizada con el servidor de Firebase. */
data class RecordsSnapshot(
    val records: List<HealthRecord>,
    val isSynced: Boolean
)
