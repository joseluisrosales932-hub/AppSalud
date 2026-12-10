package com.example.appsalud.ui.form

import android.widget.Toast
import com.example.appsalud.R
import com.example.appsalud.model.HealthRecord

/** Pantalla "ADD": crea un registro nuevo. */
class AddRecordActivity : BaseRecordFormActivity() {

    override val screenTitle: String
        get() = getString(R.string.form_add_title)

    override fun saveRecord(pressure: Int, oxygen: Int, sugar: Int) {
        repository.insert(HealthRecord(pressure = pressure, oxygen = oxygen, sugar = sugar))
        Toast.makeText(this, R.string.saved_ok, Toast.LENGTH_SHORT).show()
        finish()
    }
}
