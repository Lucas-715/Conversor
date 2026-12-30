package dev.placar

import org.junit.Assert.assertEquals
import org.junit.Test

class RegraTest {
    @Test fun partida() {
        assertEquals(2, marcar(marcar(0)))
        assertEquals(1, marcar(0))
    }
}
