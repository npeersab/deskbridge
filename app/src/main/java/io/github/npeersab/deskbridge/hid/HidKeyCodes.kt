package io.github.npeersab.deskbridge.hid

/**
 * USB HID Usage Page 0x07 (Keyboard/Keypad) and Usage Page 0x0C (Consumer Control) constants,
 * plus character mapping for streaming text from Android IME to a Windows/cross-platform PC.
 */
object HidKeyCodes {
    // Modifier bitmasks (byte 0 of Keyboard report)
    const val MOD_NONE = 0x00
    const val MOD_LEFT_CTRL = 0x01
    const val MOD_LEFT_SHIFT = 0x02
    const val MOD_LEFT_ALT = 0x04
    const val MOD_LEFT_GUI = 0x08 // Windows / Super key
    const val MOD_RIGHT_CTRL = 0x10
    const val MOD_RIGHT_SHIFT = 0x20
    const val MOD_RIGHT_ALT = 0x40
    const val MOD_RIGHT_GUI = 0x80

    // Letters (Usage Page 0x07)
    const val KEY_A = 0x04
    const val KEY_B = 0x05
    const val KEY_C = 0x06
    const val KEY_D = 0x07
    const val KEY_E = 0x08
    const val KEY_F = 0x09
    const val KEY_G = 0x0A
    const val KEY_H = 0x0B
    const val KEY_I = 0x0C
    const val KEY_J = 0x0D
    const val KEY_K = 0x0E
    const val KEY_L = 0x0F
    const val KEY_M = 0x10
    const val KEY_N = 0x11
    const val KEY_O = 0x12
    const val KEY_P = 0x13
    const val KEY_Q = 0x14
    const val KEY_R = 0x15
    const val KEY_S = 0x16
    const val KEY_T = 0x17
    const val KEY_U = 0x18
    const val KEY_V = 0x19
    const val KEY_W = 0x1A
    const val KEY_X = 0x1B
    const val KEY_Y = 0x1C
    const val KEY_Z = 0x1D

    // Numbers
    const val KEY_1 = 0x1E
    const val KEY_2 = 0x1F
    const val KEY_3 = 0x20
    const val KEY_4 = 0x21
    const val KEY_5 = 0x22
    const val KEY_6 = 0x23
    const val KEY_7 = 0x24
    const val KEY_8 = 0x25
    const val KEY_9 = 0x26
    const val KEY_0 = 0x27

    // Control & Punctuation
    const val KEY_ENTER = 0x28
    const val KEY_ESC = 0x29
    const val KEY_BACKSPACE = 0x2A
    const val KEY_TAB = 0x2B
    const val KEY_SPACE = 0x2C
    const val KEY_MINUS = 0x2D
    const val KEY_EQUAL = 0x2E
    const val KEY_LEFT_BRACE = 0x2F
    const val KEY_RIGHT_BRACE = 0x30
    const val KEY_BACKSLASH = 0x31
    const val KEY_SEMICOLON = 0x33
    const val KEY_APOSTROPHE = 0x34
    const val KEY_GRAVE = 0x35
    const val KEY_COMMA = 0x36
    const val KEY_DOT = 0x37
    const val KEY_SLASH = 0x38
    const val KEY_CAPS_LOCK = 0x39

    // Function Keys
    const val KEY_F1 = 0x3A
    const val KEY_F2 = 0x3B
    const val KEY_F3 = 0x3C
    const val KEY_F4 = 0x3D
    const val KEY_F5 = 0x3E
    const val KEY_F6 = 0x3F
    const val KEY_F7 = 0x40
    const val KEY_F8 = 0x41
    const val KEY_F9 = 0x42
    const val KEY_F10 = 0x43
    const val KEY_F11 = 0x44
    const val KEY_F12 = 0x45

    // Navigation & System
    const val KEY_PRINT_SCREEN = 0x46
    const val KEY_INSERT = 0x49
    const val KEY_HOME = 0x4A
    const val KEY_PAGE_UP = 0x4B
    const val KEY_DELETE = 0x4C
    const val KEY_END = 0x4D
    const val KEY_PAGE_DOWN = 0x4E
    const val KEY_RIGHT = 0x4F
    const val KEY_LEFT = 0x50
    const val KEY_DOWN = 0x51
    const val KEY_UP = 0x52

    // Consumer Control Usage IDs (Usage Page 0x0C)
    const val CONSUMER_BRIGHTNESS_UP = 0x006F
    const val CONSUMER_BRIGHTNESS_DOWN = 0x0070
    const val CONSUMER_NEXT_TRACK = 0x00B5
    const val CONSUMER_PREV_TRACK = 0x00B6
    const val CONSUMER_STOP = 0x00B7
    const val CONSUMER_PLAY_PAUSE = 0x00CD
    const val CONSUMER_MUTE = 0x00E2
    const val CONSUMER_VOLUME_UP = 0x00E9
    const val CONSUMER_VOLUME_DOWN = 0x00EA
    const val CONSUMER_CALCULATOR = 0x0192
    const val CONSUMER_BROWSER_HOME = 0x0223
    const val CONSUMER_BROWSER_SEARCH = 0x0221

    data class KeyOption(val label: String, val code: Int)

    val selectableKeys: List<KeyOption> = listOf(
        KeyOption("A", KEY_A), KeyOption("B", KEY_B), KeyOption("C", KEY_C),
        KeyOption("D", KEY_D), KeyOption("E", KEY_E), KeyOption("F", KEY_F),
        KeyOption("G", KEY_G), KeyOption("H", KEY_H), KeyOption("I", KEY_I),
        KeyOption("J", KEY_J), KeyOption("K", KEY_K), KeyOption("L", KEY_L),
        KeyOption("M", KEY_M), KeyOption("N", KEY_N), KeyOption("O", KEY_O),
        KeyOption("P", KEY_P), KeyOption("Q", KEY_Q), KeyOption("R", KEY_R),
        KeyOption("S", KEY_S), KeyOption("T", KEY_T), KeyOption("U", KEY_U),
        KeyOption("V", KEY_V), KeyOption("W", KEY_W), KeyOption("X", KEY_X),
        KeyOption("Y", KEY_Y), KeyOption("Z", KEY_Z),
        KeyOption("0", KEY_0), KeyOption("1", KEY_1), KeyOption("2", KEY_2),
        KeyOption("3", KEY_3), KeyOption("4", KEY_4), KeyOption("5", KEY_5),
        KeyOption("6", KEY_6), KeyOption("7", KEY_7), KeyOption("8", KEY_8),
        KeyOption("9", KEY_9),
        KeyOption("Enter", KEY_ENTER), KeyOption("Esc", KEY_ESC),
        KeyOption("Tab", KEY_TAB), KeyOption("Space", KEY_SPACE),
        KeyOption("Backspace", KEY_BACKSPACE), KeyOption("Delete", KEY_DELETE),
        KeyOption("PrintSc", KEY_PRINT_SCREEN), KeyOption("Home", KEY_HOME),
        KeyOption("End", KEY_END), KeyOption("PgUp", KEY_PAGE_UP),
        KeyOption("PgDn", KEY_PAGE_DOWN),
        KeyOption("Up", KEY_UP), KeyOption("Down", KEY_DOWN),
        KeyOption("Left", KEY_LEFT), KeyOption("Right", KEY_RIGHT),
        KeyOption("F1", KEY_F1), KeyOption("F2", KEY_F2), KeyOption("F3", KEY_F3),
        KeyOption("F4", KEY_F4), KeyOption("F5", KEY_F5), KeyOption("F6", KEY_F6),
        KeyOption("F7", KEY_F7), KeyOption("F8", KEY_F8), KeyOption("F9", KEY_F9),
        KeyOption("F10", KEY_F10), KeyOption("F11", KEY_F11), KeyOption("F12", KEY_F12)
    )

    val selectableConsumerKeys: List<KeyOption> = listOf(
        KeyOption("Play / Pause", CONSUMER_PLAY_PAUSE),
        KeyOption("Next Track", CONSUMER_NEXT_TRACK),
        KeyOption("Previous Track", CONSUMER_PREV_TRACK),
        KeyOption("Stop", CONSUMER_STOP),
        KeyOption("Volume Up", CONSUMER_VOLUME_UP),
        KeyOption("Volume Down", CONSUMER_VOLUME_DOWN),
        KeyOption("Mute", CONSUMER_MUTE),
        KeyOption("Brightness +", CONSUMER_BRIGHTNESS_UP),
        KeyOption("Brightness -", CONSUMER_BRIGHTNESS_DOWN),
        KeyOption("Calculator", CONSUMER_CALCULATOR),
        KeyOption("Browser Home", CONSUMER_BROWSER_HOME)
    )

    fun formatShortcutBadge(
        modifierMask: Int,
        keyCode: Int,
        isConsumerMedia: Boolean,
        consumerUsage: Int
    ): String {
        if (isConsumerMedia) {
            return selectableConsumerKeys.firstOrNull { it.code == consumerUsage }?.label?.uppercase()
                ?: "MEDIA"
        }
        val parts = mutableListOf<String>()
        if ((modifierMask and MOD_LEFT_CTRL) != 0) parts.add("CTRL")
        if ((modifierMask and MOD_LEFT_ALT) != 0) parts.add("ALT")
        if ((modifierMask and MOD_LEFT_SHIFT) != 0) parts.add("SHIFT")
        if ((modifierMask and MOD_LEFT_GUI) != 0) parts.add("WIN")
        val keyLabel = selectableKeys.firstOrNull { it.code == keyCode }?.label?.uppercase()
            ?: if (keyCode != 0) "KEY(0x${keyCode.toString(16).uppercase()})" else ""
        if (keyLabel.isNotEmpty()) parts.add(keyLabel)
        return parts.joinToString("+").ifEmpty { "NONE" }
    }

    /**
     * Maps a US-QWERTY character to (modifierMask, hidKeyCode).
     */
    fun charToHidKey(ch: Char): Pair<Int, Int>? = when (ch) {
        in 'a'..'z' -> MOD_NONE to (KEY_A + (ch - 'a'))
        in 'A'..'Z' -> MOD_LEFT_SHIFT to (KEY_A + (ch - 'A'))
        '1' -> MOD_NONE to KEY_1
        '2' -> MOD_NONE to KEY_2
        '3' -> MOD_NONE to KEY_3
        '4' -> MOD_NONE to KEY_4
        '5' -> MOD_NONE to KEY_5
        '6' -> MOD_NONE to KEY_6
        '7' -> MOD_NONE to KEY_7
        '8' -> MOD_NONE to KEY_8
        '9' -> MOD_NONE to KEY_9
        '0' -> MOD_NONE to KEY_0
        '!' -> MOD_LEFT_SHIFT to KEY_1
        '@' -> MOD_LEFT_SHIFT to KEY_2
        '#' -> MOD_LEFT_SHIFT to KEY_3
        '$' -> MOD_LEFT_SHIFT to KEY_4
        '%' -> MOD_LEFT_SHIFT to KEY_5
        '^' -> MOD_LEFT_SHIFT to KEY_6
        '&' -> MOD_LEFT_SHIFT to KEY_7
        '*' -> MOD_LEFT_SHIFT to KEY_8
        '(' -> MOD_LEFT_SHIFT to KEY_9
        ')' -> MOD_LEFT_SHIFT to KEY_0
        '\n' -> MOD_NONE to KEY_ENTER
        '\t' -> MOD_NONE to KEY_TAB
        ' ' -> MOD_NONE to KEY_SPACE
        '-' -> MOD_NONE to KEY_MINUS
        '_' -> MOD_LEFT_SHIFT to KEY_MINUS
        '=' -> MOD_NONE to KEY_EQUAL
        '+' -> MOD_LEFT_SHIFT to KEY_EQUAL
        '[' -> MOD_NONE to KEY_LEFT_BRACE
        '{' -> MOD_LEFT_SHIFT to KEY_LEFT_BRACE
        ']' -> MOD_NONE to KEY_RIGHT_BRACE
        '}' -> MOD_LEFT_SHIFT to KEY_RIGHT_BRACE
        '\\' -> MOD_NONE to KEY_BACKSLASH
        '|' -> MOD_LEFT_SHIFT to KEY_BACKSLASH
        ';' -> MOD_NONE to KEY_SEMICOLON
        ':' -> MOD_LEFT_SHIFT to KEY_SEMICOLON
        '\'' -> MOD_NONE to KEY_APOSTROPHE
        '"' -> MOD_LEFT_SHIFT to KEY_APOSTROPHE
        '`' -> MOD_NONE to KEY_GRAVE
        '~' -> MOD_LEFT_SHIFT to KEY_GRAVE
        ',' -> MOD_NONE to KEY_COMMA
        '<' -> MOD_LEFT_SHIFT to KEY_COMMA
        '.' -> MOD_NONE to KEY_DOT
        '>' -> MOD_LEFT_SHIFT to KEY_DOT
        '/' -> MOD_NONE to KEY_SLASH
        '?' -> MOD_LEFT_SHIFT to KEY_SLASH
        else -> null
    }
}
