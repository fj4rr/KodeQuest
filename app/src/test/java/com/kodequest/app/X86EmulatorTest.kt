package com.kodequest.app

import com.kodequest.app.viz.X86
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class X86EmulatorTest {
    private fun run(src: String) = X86.run(X86.parse(src))

    @Test fun samplesProduceExpectedResults() {
        val expected = listOf(15L, 50L, 1L, 42L)
        X86.samples.zip(expected).forEach { (sample, want) ->
            val s = run(sample.second)
            assertNull("${sample.first}: ${s.error}", s.error)
            assertTrue(s.halted)
            assertEquals(sample.first, want, s.reg("rax"))
            assertEquals("${sample.first}: stack seimbang", X86.STACK_TOP, s.reg("rsp"))
        }
    }

    @Test fun signedJumps() {
        val s = run("mov rax, -5\ncmp rax, 3\njl kecil\nmov rbx, 0\nret\nkecil:\nmov rbx, 1\nret")
        assertEquals(1L, s.reg("rbx"))
    }

    @Test fun unsignedJumpBelow() {
        val s = run("mov rax, 1\ncmp rax, 2\njb ya\nmov rbx, 9\nret\nya:\nmov rbx, 7\nret")
        assertEquals(7L, s.reg("rbx"))
    }

    @Test fun thirtyTwoBitWritesZeroExtend() {
        val s = run("mov rax, -1\nmov eax, 5\nret")
        assertEquals(5L, s.reg("rax"))
    }

    @Test fun parseErrorsAreReported() {
        val e = runCatching { X86.parse("mov rax\n") }.exceptionOrNull()
        assertTrue(e is X86.ParseError)
        val e2 = runCatching { X86.parse("jmp entah") }.exceptionOrNull()
        assertTrue(e2 is X86.ParseError)
    }

    @Test fun infiniteLoopStops() {
        val s = run("l:\njmp l")
        assertTrue(s.halted)
        assertTrue(s.error != null)
    }
}
