package io.github.npeersab.deskbridge.hid

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class HidReportEncoderTest {

    @Test
    fun `buildKeyboardReport encodes modifiers and keycodes`() {
        val report = HidReportEncoder.buildKeyboardReport(
            HidKeyCodes.MOD_LEFT_CTRL or HidKeyCodes.MOD_LEFT_SHIFT,
            HidKeyCodes.KEY_ESC
        )
        assertEquals(8, report.size)
        assertEquals((HidKeyCodes.MOD_LEFT_CTRL or HidKeyCodes.MOD_LEFT_SHIFT).toByte(), report[0])
        assertEquals(0x00.toByte(), report[1])
        assertEquals(HidKeyCodes.KEY_ESC.toByte(), report[2])
        assertEquals(0x00.toByte(), report[3])
    }

    @Test
    fun `splitMouseDeltas breaks large movements into signed 127 chunks`() {
        val reports = HidReportEncoder.splitMouseDeltas(
            buttonsMask = HidConstants.MOUSE_BUTTON_LEFT,
            totalDx = 300,
            totalDy = -200,
            totalVWheel = 3
        )
        assertEquals(3, reports.size)
        assertArrayEquals(byteArrayOf(0x01, 127, -127, 3, 0), reports[0])
        assertArrayEquals(byteArrayOf(0x01, 127, -73, 0, 0), reports[1])
        assertArrayEquals(byteArrayOf(0x01, 46, 0, 0, 0), reports[2])
    }

    @Test
    fun `buildConsumerReport encodes 16-bit usage little endian`() {
        val report = HidReportEncoder.buildConsumerReport(HidKeyCodes.CONSUMER_BROWSER_HOME) // 0x0223
        assertArrayEquals(byteArrayOf(0x23, 0x02), report)
    }

    @Test
    fun `charToHidKey maps uppercase and symbols with shift`() {
        val upperA = HidKeyCodes.charToHidKey('A')
        assertNotNull(upperA)
        assertEquals(HidKeyCodes.MOD_LEFT_SHIFT to HidKeyCodes.KEY_A, upperA)

        val bang = HidKeyCodes.charToHidKey('!')
        assertEquals(HidKeyCodes.MOD_LEFT_SHIFT to HidKeyCodes.KEY_1, bang)
    }
}
