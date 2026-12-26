package com.example.perro20.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal const val ROBOT_UNREACHABLE =
    "Couldn't reach the robot at 192.168.4.1. Join its Wi-Fi and try again."

/**
 * Keeps the phone on the robot access point (192.168.4.0/24) so traffic
 * is not sent out over mobile data.
 */
class RobotNetwork(context: Context) {
    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    suspend fun acquire(): HeldNetwork {
        findRobotWifi()?.let { return it }
        return requestWifi()
    }

    fun bind(network: Network) {
        connectivityManager.bindProcessToNetwork(network)
    }

    fun unbind() {
        connectivityManager.bindProcessToNetwork(null)
    }

    private fun findRobotWifi(): HeldNetwork? {
        @Suppress("DEPRECATION")
        val networks = connectivityManager.allNetworks
        val network = networks.firstOrNull { candidate ->
            val capabilities = connectivityManager.getNetworkCapabilities(candidate) ?: return@firstOrNull false
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) && isRobotLan(candidate)
        } ?: return null
        return HeldNetwork(network) {}
    }

    private fun isRobotLan(network: Network): Boolean {
        val properties = connectivityManager.getLinkProperties(network) ?: return false
        return properties.linkAddresses.any { linkAddress ->
            linkAddress.address.hostAddress?.startsWith(ROBOT_SUBNET) == true
        }
    }

    private suspend fun requestWifi(): HeldNetwork = suspendCancellableCoroutine { continuation ->
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        lateinit var callback: ConnectivityManager.NetworkCallback
        callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (!continuation.isActive) return
                continuation.resume(
                    HeldNetwork(network) {
                        runCatching { connectivityManager.unregisterNetworkCallback(callback) }
                    }
                )
            }

            override fun onUnavailable() {
                runCatching { connectivityManager.unregisterNetworkCallback(callback) }
                if (continuation.isActive) {
                    continuation.resumeWithException(IOException(ROBOT_UNREACHABLE))
                }
            }
        }

        continuation.invokeOnCancellation {
            runCatching { connectivityManager.unregisterNetworkCallback(callback) }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            connectivityManager.requestNetwork(request, callback, REQUEST_TIMEOUT_MS)
        } else {
            connectivityManager.requestNetwork(request, callback)
        }
    }

    private companion object {
        const val ROBOT_SUBNET = "192.168.4."
        const val REQUEST_TIMEOUT_MS = 10_000
    }
}

class HeldNetwork(
    val network: Network,
    private val releaseCallback: () -> Unit,
) {
    fun release() = releaseCallback()
}
