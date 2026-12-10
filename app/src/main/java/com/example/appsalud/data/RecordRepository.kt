package com.example.appsalud.data

import android.content.Context
import android.widget.Toast
import com.example.appsalud.R
import com.example.appsalud.model.HealthRecord
import com.example.appsalud.model.RecordsSnapshot
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query

/**
 * Única puerta de acceso a los datos (Cloud Firestore).
 * Firestore guarda una copia local, así que también funciona sin internet
 * y sincroniza solo cuando la conexión regresa.
 */
class RecordRepository(context: Context) {

    private val appContext = context.applicationContext
    private val collection = FirebaseFirestore.getInstance().collection(COLLECTION)

    /** Escucha los registros en tiempo real. Hay que cancelar el listener en onStop. */
    fun listen(onChange: (RecordsSnapshot) -> Unit): ListenerRegistration =
        collection.orderBy(FIELD_TIMESTAMP, Query.Direction.DESCENDING)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    showError()
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener

                val records = snapshot.documents.mapNotNull { it.toRecord() }
                val synced = !snapshot.metadata.isFromCache && !snapshot.metadata.hasPendingWrites()
                onChange(RecordsSnapshot(records, synced))
            }

    fun insert(record: HealthRecord) = write(collection.document(), record)

    fun update(record: HealthRecord) = write(collection.document(record.id), record)

    /** Vuelve a crear un registro con su mismo id (botón "Deshacer"). */
    fun restore(record: HealthRecord) = write(collection.document(record.id), record)

    fun delete(id: String) {
        collection.document(id).delete().addOnFailureListener { showError() }
    }

    private fun write(ref: DocumentReference, record: HealthRecord) {
        ref.set(record.toMap()).addOnFailureListener { showError() }
    }

    private fun showError() {
        Toast.makeText(appContext, R.string.error_sync, Toast.LENGTH_LONG).show()
    }

    private fun HealthRecord.toMap(): Map<String, Any> = mapOf(
        FIELD_PRESSURE to pressure,
        FIELD_OXYGEN to oxygen,
        FIELD_SUGAR to sugar,
        FIELD_TIMESTAMP to timestamp
    )

    private fun DocumentSnapshot.toRecord(): HealthRecord? {
        val pressure = getLong(FIELD_PRESSURE)?.toInt() ?: return null
        val oxygen = getLong(FIELD_OXYGEN)?.toInt() ?: return null
        val sugar = getLong(FIELD_SUGAR)?.toInt() ?: return null
        val timestamp = getLong(FIELD_TIMESTAMP) ?: 0L
        return HealthRecord(id, pressure, oxygen, sugar, timestamp)
    }

    private companion object {
        const val COLLECTION = "records"
        const val FIELD_PRESSURE = "pressure"
        const val FIELD_OXYGEN = "oxygen"
        const val FIELD_SUGAR = "sugar"
        const val FIELD_TIMESTAMP = "timestamp"
    }
}
