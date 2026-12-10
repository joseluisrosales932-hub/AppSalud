package com.example.appsalud.util

import com.example.appsalud.R
import com.google.android.material.textfield.TextInputLayout

object Validator {

    /** Lee un entero del campo; si no es válido muestra el error y regresa null. */
    fun readInt(layout: TextInputLayout, min: Int, max: Int): Int? {
        val context = layout.context
        val text = layout.editText?.text?.toString()?.trim().orEmpty()
        val value = text.toIntOrNull()
        return when {
            text.isEmpty() -> {
                layout.error = context.getString(R.string.error_required)
                null
            }
            value == null || value !in min..max -> {
                layout.error = context.getString(R.string.error_range, min, max)
                null
            }
            else -> {
                layout.error = null
                value
            }
        }
    }
}
