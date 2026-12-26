package com.example.perro20

import com.example.perro20.data.RobotInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class RobotInfoTest {
    @Test
    fun parse_readsFirmwareInfo() {
        val info = RobotInfo.parse(
            """{"name":"PERRO R&D","mac":"AA:BB:CC:DD:EE:FF","firmware":"6d0a227-dirty","stage":"R & D","ip":"192.168.4.1"}"""
        )

        assertEquals("PERRO R&D", info.name)
        assertEquals("AA:BB:CC:DD:EE:FF", info.mac)
        assertEquals("6d0a227-dirty", info.firmware)
        assertEquals("R & D", info.stage)
        assertEquals("192.168.4.1", info.ip)
    }
}
