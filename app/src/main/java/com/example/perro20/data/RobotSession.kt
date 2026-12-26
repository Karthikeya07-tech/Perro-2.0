package com.example.perro20.data

import android.content.Context
import android.net.Network
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Binds to the robot Wi-Fi and reads firmware info from GET /api/info.
 */
class RobotSession(context: Context) {
    private val robotNetwork = RobotNetwork(context)

    suspend fun fetchInfo(): RobotInfo = withContext(Dispatchers.IO) {
        val held = robotNetwork.acquire()
        try {
            robotNetwork.bind(held.network)
            readInfo(held.network)
        } catch (error: JSONException) {
            throw IOException("The robot reply was not valid info.", error)
        } catch (error: IOException) {
            throw IOException(ROBOT_UNREACHABLE, error)
        } finally {
            held.release()
            robotNetwork.unbind()
        }
    }

    private fun readInfo(network: Network): RobotInfo {
        val connection = network.openConnection(URL(INFO_URL)) as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IOException("Robot info request failed ($code).")
            }
            return RobotInfo.parse(body)
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val INFO_URL = "http://192.168.4.1/api/info"
    }
}
