package com.example.perro20.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.perro20.data.ActionReply
import com.example.perro20.data.RobotAction
import com.example.perro20.data.RobotControls
import com.example.perro20.data.commandsFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ControlsLink {
    Connecting,
    Ready,
    Closed,
}

data class ControlsUiState(
    val link: ControlsLink = ControlsLink.Connecting,
    val robotName: String = "PERRO",
    val active: RobotAction? = null,
    val status: String = "Connecting to PERRO",
    val error: String? = null,
    val busy: Boolean = false,
)

class ControlsViewModel(application: Application) : AndroidViewModel(application) {
    private val controls = RobotControls(application)
    private val _state = MutableStateFlow(ControlsUiState())
    val state: StateFlow<ControlsUiState> = _state.asStateFlow()
    private var connectJob: Job? = null

    init {
        connect()
    }

    fun connect() {
        connectJob?.cancel()
        connectJob = viewModelScope.launch {
            _state.value = ControlsUiState(robotName = _state.value.robotName)
            try {
                controls.connect(
                    onEvent = { reply ->
                        viewModelScope.launch { applyUnsolicited(reply) }
                    },
                    onClosed = { message ->
                        viewModelScope.launch {
                            _state.update {
                                it.copy(
                                    link = ControlsLink.Closed,
                                    status = "Not connected",
                                    error = message,
                                    busy = false,
                                )
                            }
                        }
                    },
                )
                _state.update { current ->
                    current.copy(
                        link = ControlsLink.Ready,
                        status = if (current.active == null) "Ready" else current.status,
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        link = ControlsLink.Closed,
                        status = "Not connected",
                        error = error.message ?: "Couldn't connect to the robot.",
                    )
                }
            }
        }
    }

    fun perform(action: RobotAction) {
        val current = _state.value
        if (current.link != ControlsLink.Ready || current.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            try {
                var active = _state.value.active
                for (wire in commandsFor(active, action)) {
                    when (val reply = controls.send(wire)) {
                        is ActionReply.Started -> {
                            active = RobotAction.fromWire(reply.action)
                            _state.update {
                                it.copy(
                                    active = active,
                                    status = statusFor(reply),
                                    error = null,
                                )
                            }
                        }
                        ActionReply.Stopped -> {
                            active = null
                            _state.update {
                                it.copy(active = null, status = "Stopped", error = null)
                            }
                        }
                        is ActionReply.Failed -> {
                            _state.update { it.copy(error = reply.error, status = reply.error) }
                            break
                        }
                        is ActionReply.Hello -> Unit
                    }
                }
            } catch (error: TimeoutCancellationException) {
                _state.update { it.copy(error = "The robot did not answer.", status = "No reply") }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        error = error.message ?: "Couldn't send the action.",
                        status = "Not sent",
                    )
                }
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }

    override fun onCleared() {
        val walking = _state.value.active?.holds == true
        controls.disconnect(stopWalk = walking)
        super.onCleared()
    }

    private fun applyUnsolicited(reply: ActionReply) {
        when (reply) {
            is ActionReply.Hello -> _state.update { it.copy(robotName = reply.info.name) }
            is ActionReply.Started -> {
                val active = RobotAction.fromWire(reply.action)
                _state.update { it.copy(active = active, status = statusFor(reply), error = null) }
            }
            ActionReply.Stopped -> _state.update { it.copy(active = null, status = "Stopped", error = null) }
            is ActionReply.Failed -> _state.update { it.copy(error = reply.error, status = reply.error) }
        }
    }

    private fun statusFor(reply: ActionReply.Started): String {
        val action = RobotAction.fromWire(reply.action) ?: return "Playing"
        return if (action.holds) "${action.label} until stop" else action.label
    }
}
