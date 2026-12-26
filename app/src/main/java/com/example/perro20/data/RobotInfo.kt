package com.example.perro20.data

import org.json.JSONObject

/**
 * Identity reported by the robot firmware.
 *
 * The same object is served by GET http://192.168.4.1/api/info, as the first
 * text frame on ws://192.168.4.1/ws, and as the reply to {"action":"info"}.
 * [mac] is the access-point MAC. [firmware] is this build's version.
 * [ip] is the robot's address, always 192.168.4.1.
 */
data class RobotInfo(
    val name: String,
    val mac: String,
    val firmware: String,
    val stage: String,
    val ip: String,
) {
    companion object {
        fun parse(json: String): RobotInfo {
            val payload = JSONObject(json)
            return RobotInfo(
                name = payload.getString("name"),
                mac = payload.getString("mac"),
                firmware = payload.getString("firmware"),
                stage = payload.getString("stage"),
                ip = payload.getString("ip"),
            )
        }
    }
}
