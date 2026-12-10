package com.example.appsalud.ui.form

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.appsalud.R
import com.example.appsalud.model.HealthRecord

/** Pantalla "EDIT": recibe un registro, lo muestra en el formulario y lo actualiza. */
class EditRecordActivity : BaseRecordFormActivity() {

    private var record: HealthRecord? = null

    override val screenTitle: String
        get() = getString(R.string.form_edit_title)

    override fun onFormReady() {
        val id = intent.getStringExtra(EXTRA_ID)
        if (id.isNullOrEmpty()) {
            finish()
            return
        }
        val loaded = HealthRecord(
            id = id,
            pressure = intent.getIntExtra(EXTRA_PRESSURE, 0),
            oxygen = intent.getIntExtra(EXTRA_OXYGEN, 0),
            sugar = intent.getIntExtra(EXTRA_SUGAR, 0),
            timestamp = intent.getLongExtra(EXTRA_TIMESTAMP, 0L)
        )
        record = loaded
        binding.etPressure.setText(loaded.pressure.toString())
        binding.etOxygen.setText(loaded.oxygen.toString())
        binding.etSugar.setText(loaded.sugar.toString())
    }

    override fun saveRecord(pressure: Int, oxygen: Int, sugar: Int) {
        val current = record ?: return
        repository.update(current.copy(pressure = pressure, oxygen = oxygen, sugar = sugar))
        Toast.makeText(this, R.string.updated_ok, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        private const val EXTRA_ID = "extra_id"
        private const val EXTRA_PRESSURE = "extra_pressure"
        private const val EXTRA_OXYGEN = "extra_oxygen"
        private const val EXTRA_SUGAR = "extra_sugar"
        private const val EXTRA_TIMESTAMP = "extra_timestamp"

        fun newIntent(context: Context, record: HealthRecord) =
            Intent(context, EditRecordActivity::class.java)
                .putExtra(EXTRA_ID, record.id)
                .putExtra(EXTRA_PRESSURE, record.pressure)
                .putExtra(EXTRA_OXYGEN, record.oxygen)
                .putExtra(EXTRA_SUGAR, record.sugar)
                .putExtra(EXTRA_TIMESTAMP, record.timestamp)
    }
}
