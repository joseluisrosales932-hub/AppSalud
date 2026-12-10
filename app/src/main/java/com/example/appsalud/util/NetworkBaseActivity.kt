package com.example.appsalud.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.appsalud.R
import com.google.android.material.button.MaterialButton

/**
 * Actividad base con monitoreo de red en tiempo real:
 * - Si entras sin internet o desactivas el internet estando dentro de la app,
 *   bloquea completamente la interfaz con un aviso modal no cancelable.
 * - Cuando regresa el internet, muestra la opción "Actualizar" para recargar la pantalla.
 */
open class NetworkBaseActivity : AppCompatActivity() {

    private var noInternetDialog: AlertDialog? = null
    private lateinit var connectivityManager: ConnectivityManager
    private var isCallbackRegistered = false

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            runOnUiThread {
                if (hasInternetConnection()) {
                    onInternetRestored()
                }
            }
        }

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            runOnUiThread {
                val valid = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                if (valid) {
                    onInternetRestored()
                } else {
                    showBlockingNoInternetDialog()
                }
            }
        }

        override fun onLost(network: Network) {
            runOnUiThread {
                if (!hasInternetConnection()) {
                    showBlockingNoInternetDialog()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }

    override fun onResume() {
        super.onResume()
        registerNetworkMonitor()
        if (!hasInternetConnection()) {
            showBlockingNoInternetDialog()
        } else if (noInternetDialog?.isShowing == true) {
            onInternetRestored()
        }
    }

    override fun onPause() {
        super.onPause()
        unregisterNetworkMonitor()
    }

    override fun onDestroy() {
        noInternetDialog?.dismiss()
        noInternetDialog = null
        super.onDestroy()
    }

    private fun registerNetworkMonitor() {
        if (isCallbackRegistered) return
        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager.registerNetworkCallback(request, networkCallback)
            isCallbackRegistered = true
        } catch (_: Exception) {
        }
    }

    private fun unregisterNetworkMonitor() {
        if (!isCallbackRegistered) return
        try {
            connectivityManager.unregisterNetworkCallback(networkCallback)
        } catch (_: Exception) {
        } finally {
            isCallbackRegistered = false
        }
    }

    protected fun hasInternetConnection(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun showBlockingNoInternetDialog() {
        if (isFinishing || isDestroyed) return

        val existing = noInternetDialog
        if (existing != null && existing.isShowing) {
            // Si estaba en estado de "Actualizar" y se volvió a ir el internet, regresarlo a bloqueo
            existing.findViewById<ImageView>(R.id.ivNoNetIcon)?.apply {
                setImageResource(android.R.drawable.stat_notify_error)
                setColorFilter(ContextCompat.getColor(this@NetworkBaseActivity, R.color.danger))
            }
            existing.findViewById<TextView>(R.id.tvNoNetTitle)?.setText(R.string.no_internet_title)
            existing.findViewById<TextView>(R.id.tvNoNetMessage)?.setText(R.string.no_internet_message)
            existing.findViewById<ProgressBar>(R.id.progressConnection)?.visibility = View.VISIBLE
            existing.findViewById<MaterialButton>(R.id.btnRefreshConnection)?.visibility = View.GONE
            return
        }

        val view = layoutInflater.inflate(R.layout.dialog_no_internet, null)
        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(false)
            .create()

        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
        noInternetDialog = dialog
    }

    private fun onInternetRestored() {
        val dialog = noInternetDialog ?: return
        if (!dialog.isShowing) return

        dialog.findViewById<ImageView>(R.id.ivNoNetIcon)?.apply {
            setImageResource(android.R.drawable.presence_online)
            setColorFilter(ContextCompat.getColor(this@NetworkBaseActivity, R.color.primary))
        }
        dialog.findViewById<TextView>(R.id.tvNoNetTitle)?.setText(R.string.internet_restored_title)
        dialog.findViewById<TextView>(R.id.tvNoNetMessage)?.setText(R.string.internet_restored_message)
        dialog.findViewById<ProgressBar>(R.id.progressConnection)?.visibility = View.GONE

        val btnRefresh = dialog.findViewById<MaterialButton>(R.id.btnRefreshConnection)
        btnRefresh?.visibility = View.VISIBLE
        btnRefresh?.setOnClickListener {
            if (hasInternetConnection()) {
                dialog.dismiss()
                noInternetDialog = null
                onNetworkRefreshRequested()
            } else {
                showBlockingNoInternetDialog()
            }
        }
    }

    /** Se ejecuta cuando el usuario presiona "Actualizar" al recuperar el internet. */
    protected open fun onNetworkRefreshRequested() {
        recreate()
    }
}
