package com.example.perro20.data

import org.json.JSONException
import org.json.JSONObject

/**
 * Actions the firmware accepts on ws://192.168.4.1/ws as {"action":"<wire>"}.
 * [holds] actions keep running until {"action":"stop"}.
 */
enum class RobotAction(
    val wire: String,
    val label: String,
    val holds: Boolean,
) {
    NEUTRAL("neutral", "Neutral", false),
    FRONT("front", "Forward", true),
    BACK("back", "Back", true),
    MOVE_LEFT("move-left", "Left", true),
    MOVE_RIGHT("move-right", "Right", true),
    TURN_LEFT("turn-left", "Turn left", true),
    TURN_RIGHT("turn-right", "Turn right", true),
    BOW("bow", "Bow", false),
    SHAKE("shake", "Shake", false),
    SHAKE_OFF("shake-off", "Shake off", false),
    SIT("sit", "Sit", false),
    STAND("stand", "Stand", false),
    TILT_LEFT("tilt-left", "Tilt left", false),
    TILT_RIGHT("tilt-right", "Tilt right", false),
    DIG("dig", "Dig", false),
    PEE("pee", "Pee", false),
    STOP("stop", "Stop", false);

    companion object {
        fun fromWire(wire: String): RobotAction? = entries.firstOrNull { it.wire == wire }
    }
}

sealed interface ActionReply {
    data class Hello(val info: RobotInfo) : ActionReply
    data class Started(val action: String) : ActionReply
    data object Stopped : ActionReply
    data class Failed(val error: String) : ActionReply

    companion object {
        fun parse(json: String): ActionReply {
            val payload = JSONObject(json)
            if (payload.has("name") && payload.has("mac")) {
                return Hello(RobotInfo.parse(json))
            }
            if (!payload.has("ok")) {
                throw JSONException("Unexpected reply from the robot.")
            }
            if (!payload.getBoolean("ok")) {
                val error = payload.optString("error").ifBlank { "The robot rejected the action." }
                return Failed(error)
            }
            if (payload.optBoolean("stop_requested", false)) {
                return Stopped
            }
            if (payload.optBoolean("started", false)) {
                return Started(payload.optString("action"))
            }
            throw JSONException("Unexpected reply from the robot.")
        }
    }
}

/**
 * A walk keeps running until stop, and only one action can play at a time.
 * Tapping the active walk again sends stop. Starting anything else during a
 * walk sends stop first.
 */
fun commandsFor(active: RobotAction?, requested: RobotAction): List<String> {
    if (requested == RobotAction.STOP) return listOf(RobotAction.STOP.wire)
    if (active == requested && requested.holds) return listOf(RobotAction.STOP.wire)
    if (active?.holds == true) return listOf(RobotAction.STOP.wire, requested.wire)
    return listOf(requested.wire)
}
