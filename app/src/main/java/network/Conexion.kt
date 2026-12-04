package com.example.staffnest.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

fun tieneConexion(contexto: Context): Boolean {
    val manager = contexto.getSystemService(
        Context.CONNECTIVITY_SERVICE
    ) as ConnectivityManager

    val red = manager.activeNetwork ?: return false

    val capacidades = manager.getNetworkCapabilities(red) ?: return false

    return capacidades.hasCapability(
        NetworkCapabilities.NET_CAPABILITY_INTERNET
    ) && capacidades.hasCapability(
        NetworkCapabilities.NET_CAPABILITY_VALIDATED
    )
}