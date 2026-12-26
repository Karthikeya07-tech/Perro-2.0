package com.example.perro20

import com.example.perro20.data.ActionReply
import com.example.perro20.data.RobotAction
import com.example.perro20.data.commandsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RobotProtocolTest {
    @Test
    fun parse_startedReply() {
        val reply = ActionReply.parse("""{"ok":true,"action":"front","started":true}""")
        assertEquals(ActionReply.Started("front"), reply)
    }

    @Test
    fun parse_stopReply() {
        val reply = ActionReply.parse("""{"ok":true,"stop_requested":true}""")
        assertEquals(ActionReply.Stopped, reply)
    }

    @Test
    fun parse_motorError() {
        val reply = ActionReply.parse("""{"ok":false,"error":"all 12 motors must be detected"}""")
        assertEquals(ActionReply.Failed("all 12 motors must be detected"), reply)
    }

    @Test
    fun parse_helloFrame() {
        val reply = ActionReply.parse(
            """{"name":"PERRO R&D","mac":"AA:BB:CC:DD:EE:FF","firmware":"6d0a227-dirty","stage":"R & D","ip":"192.168.4.1"}"""
        )
        assertTrue(reply is ActionReply.Hello)
        assertEquals("PERRO R&D", (reply as ActionReply.Hello).info.name)
    }

    @Test
    fun commands_stopAWalkBeforeTheNextAction() {
        assertEquals(listOf("front"), commandsFor(null, RobotAction.FRONT))
        assertEquals(listOf("stop", "back"), commandsFor(RobotAction.FRONT, RobotAction.BACK))
        assertEquals(listOf("stop", "bow"), commandsFor(RobotAction.FRONT, RobotAction.BOW))
        assertEquals(listOf("stop"), commandsFor(RobotAction.FRONT, RobotAction.FRONT))
        assertEquals(listOf("stop"), commandsFor(RobotAction.FRONT, RobotAction.STOP))
        assertEquals(listOf("sit"), commandsFor(RobotAction.BOW, RobotAction.SIT))
    }
}
