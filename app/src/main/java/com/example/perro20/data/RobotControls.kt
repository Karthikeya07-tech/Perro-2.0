package com.example.perro20.data

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * WebSocket to ws://192.168.4.1/ws on the robot access point.
 * The first text frame is the same info object as GET /api/info.
 * Later frames are replies to {"action":"..."}.
 */
class RobotControls(context: Context) {
    private val robotNetwork = RobotNetwork(context)
    private val lock = Any()
    private val connectLock = Mutex()
    private val session = AtomicInteger(0)

    private var httpClient: OkHttpClient? = null
    private var webSocket: WebSocket? = null
    private var held: HeldNetwork? = null
    private var pending: CompletableDeferred<ActionReply>? = null
    private var onEvent: ((ActionReply) -> Unit)? = null
    private var onClosed: ((String) -> Unit)? = null

    suspend fun connect(
        onEvent: (ActionReply) -> Unit,
        onClosed: (String) -> Unit,
    ) {
        connectLock.withLock {
            disconnect(stopWalk = false)
            this.onEvent = onEvent
            this.onClosed = onClosed
            val sessionId = session.incrementAndGet()
            try {
                val acquired = robotNetwork.acquire()
                held = acquired
                robotNetwork.bind(acquired.network)

                val client = OkHttpClient.Builder()
                    .socketFactory(acquired.network.socketFactory)
                    .connectTimeout(8, TimeUnit.SECONDS)
                    .readTimeout(0, TimeUnit.MILLISECONDS)
                    .build()
                httpClient = client

                suspendCancellableCoroutine<Unit> { continuation ->
                    val request = Request.Builder().url(SOCKET_URL).build()
                    val socket = client.newWebSocket(request, object : WebSocketListener() {
                        override fun onOpen(webSocket: WebSocket, response: Response) {
                            if (sessionId != session.get()) return
                            if (continuation.isActive) continuation.resume(Unit)
                        }

                        override fun onMessage(webSocket: WebSocket, text: String) {
                            if (sessionId != session.get()) return
                            onFrame(text)
                        }

                        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                            if (sessionId != session.get()) return
                            val message = t.message ?: "The robot connection closed."
                            if (continuation.isActive) {
                                continuation.resumeWithException(IOException(message, t))
                            } else {
                                onClosed?.invoke(message)
                            }
                        }
                    })
                    webSocket = socket
                    continuation.invokeOnCancellation {
                        if (sessionId == session.get()) disconnect(stopWalk = false)
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (session.get() == sessionId) disconnect(stopWalk = false)
                throw error
            }
        }
    }

    suspend fun send(action: String): ActionReply {
        val socket = webSocket ?: throw IOException("Not connected to the robot.")
        val deferred = CompletableDeferred<ActionReply>()
        synchronized(lock) { pending = deferred }
        val payload = JSONObject().put("action", action).toString()
        if (!socket.send(payload)) {
            synchronized(lock) { if (pending === deferred) pending = null }
            throw IOException("Couldn't send the action.")
        }
        return try {
            withTimeout(6_000) { deferred.await() }
        } finally {
            synchronized(lock) { if (pending === deferred) pending = null }
        }
    }

    fun disconnect(stopWalk: Boolean) {
        session.incrementAndGet()
        val socket = webSocket
        webSocket = null
        if (stopWalk) {
            socket?.send(JSONObject().put("action", RobotAction.STOP.wire).toString())
        }
        socket?.close(1000, null)
        val waiter = synchronized(lock) {
            val current = pending
            pending = null
            current
        }
        waiter?.cancel()
        httpClient?.dispatcher?.executorService?.shutdown()
        httpClient = null
        held?.release()
        held = null
        robotNetwork.unbind()
        onEvent = null
        onClosed = null
    }

    private fun onFrame(text: String) {
        val reply = try {
            ActionReply.parse(text)
        } catch (error: JSONException) {
            ActionReply.Failed(error.message ?: "Unexpected reply from the robot.")
        }
        val waiter = synchronized(lock) { pending }
        if (waiter != null && reply !is ActionReply.Hello) {
            synchronized(lock) { if (pending === waiter) pending = null }
            waiter.complete(reply)
        } else {
            onEvent?.invoke(reply)
        }
    }

    private companion object {
        const val SOCKET_URL = "ws://192.168.4.1/ws"
    }
}
