package io.github.npeersab.deskbridge.hid

import kotlin.math.abs
import kotlin.math.sign

/**
 * Pure encoder functions producing raw HID report byte arrays matching HidConstants.COMPOSITE_HID_DESCRIPTOR.
 */
object HidReportEncoder {

    fun buildKeyboardReport(modifierMask: Int, vararg keyCodes: Int): ByteArray {
        val report = ByteArray(8)
        report[0] = (modifierMask and 0xFF).toByte()
        report[1] = 0x00 // Reserved
        for (i in 0 until minOf(6, keyCodes.size)) {
            report[2 + i] = (keyCodes[i] and 0xFF).toByte()
        }
        return report
    }

    fun buildMouseReport(
        buttonsMask: Int,
        dx: Int,
        dy: Int,
        vWheel: Int = 0,
        hWheel: Int = 0
    ): ByteArray {
        return byteArrayOf(
            (buttonsMask and 0x1F).toByte(),
            dx.coerceIn(-127, 127).toByte(),
            dy.coerceIn(-127, 127).toByte(),
            vWheel.coerceIn(-127, 127).toByte(),
            hWheel.coerceIn(-127, 127).toByte()
        )
    }

    fun buildConsumerReport(usageId: Int): ByteArray {
        return byteArrayOf(
            (usageId and 0xFF).toByte(),
            ((usageId ushr 8) and 0xFF).toByte()
        )
    }

    /**
     * Splits arbitrarily large mouse movement or scroll deltas into sequential HID reports
     * bounded by signed 8-bit [-127, 127] limits.
     */
    fun splitMouseDeltas(
        buttonsMask: Int,
        totalDx: Int,
        totalDy: Int,
        totalVWheel: Int = 0,
        totalHWheel: Int = 0
    ): List<ByteArray> {
        var remX = totalDx
        var remY = totalDy
        var remV = totalVWheel
        var remH = totalHWheel

        if (remX == 0 && remY == 0 && remV == 0 && remH == 0) {
            return listOf(buildMouseReport(buttonsMask, 0, 0, 0, 0))
        }

        val reports = mutableListOf<ByteArray>()
        while (remX != 0 || remY != 0 || remV != 0 || remH != 0) {
            val stepX = clampStep(remX)
            val stepY = clampStep(remY)
            val stepV = clampStep(remV)
            val stepH = clampStep(remH)
            reports.add(buildMouseReport(buttonsMask, stepX, stepY, stepV, stepH))
            remX -= stepX
            remY -= stepY
            remV -= stepV
            remH -= stepH
        }
        return reports
    }

    private fun clampStep(value: Int): Int {
        if (value == 0) return 0
        return if (abs(value) <= 127) value else value.sign * 127
    }
}
