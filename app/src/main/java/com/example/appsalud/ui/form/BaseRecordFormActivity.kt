package com.example.appsalud.ui.form

import android.os.Bundle
import com.example.appsalud.util.NetworkBaseActivity
import com.example.appsalud.data.RecordRepository
import com.example.appsalud.databinding.ActivityRecordFormBinding
import com.example.appsalud.util.Validator
import com.example.appsalud.util.applySystemBarInsets

/**
 * Formulario compartido por "Agregar" y "Editar".
 * Las subclases solo definen el título, qué hacer al guardar y cómo precargar datos.
 */
abstract class BaseRecordFormActivity : NetworkBaseActivity() {

    protected lateinit var binding: ActivityRecordFormBinding
    protected lateinit var repository: RecordRepository

    protected abstract val screenTitle: String
    protected abstract fun saveRecord(pressure: Int, oxygen: Int, sugar: Int)
    protected open fun onFormReady() = Unit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        repository = RecordRepository(applicationContext)

        binding.toolbar.title = screenTitle
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnSave.setOnClickListener { validateAndSave() }

        onFormReady()
    }

    private fun validateAndSave() {
        // Se validan los tres para mostrar todos los errores a la vez.
        val pressure = Validator.readInt(binding.tilPressure, 50, 250)
        val oxygen = Validator.readInt(binding.tilOxygen, 50, 100)
        val sugar = Validator.readInt(binding.tilSugar, 20, 600)

        if (pressure != null && oxygen != null && sugar != null) {
            saveRecord(pressure, oxygen, sugar)
        }
    }
}
