package com.bluetooth.keyboard

/**
 * USB HID Keyboard/Keypad Usage IDs (Page 0x07)
 * Based on USB HID Usage Tables v1.12
 */
object KeyCodes {
    // Modifier keys (0xE0-0xE7)
    const val MODIFIER_LEFT_CTRL   = 0xE0
    const val MODIFIER_LEFT_SHIFT  = 0xE1
    const val MODIFIER_LEFT_ALT    = 0xE2
    const val MODIFIER_LEFT_GUI    = 0xE3
    const val MODIFIER_RIGHT_CTRL  = 0xE4
    const val MODIFIER_RIGHT_SHIFT = 0xE5
    const val MODIFIER_RIGHT_ALT   = 0xE6
    const val MODIFIER_RIGHT_GUI   = 0xE7

    // Letters (a-z)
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

    // Numbers (0-9)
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

    // Control keys
    const val KEY_ENTER      = 0x28
    const val KEY_ESCAPE     = 0x29
    const val KEY_BACKSPACE  = 0x2A
    const val KEY_TAB        = 0x2B
    const val KEY_SPACE      = 0x2C

    // Navigation keys
    const val KEY_INSERT     = 0x49
    const val KEY_HOME       = 0x4A
    const val KEY_PAGE_UP    = 0x4B
    const val KEY_DELETE     = 0x4C
    const val KEY_END        = 0x4D
    const val KEY_PAGE_DOWN  = 0x4E
    const val KEY_RIGHT      = 0x4F
    const val KEY_LEFT       = 0x50
    const val KEY_DOWN       = 0x51
    const val KEY_UP         = 0x52

    // Function keys
    const val KEY_F1  = 0x3A
    const val KEY_F2  = 0x3B
    const val KEY_F3  = 0x3C
    const val KEY_F4  = 0x3D
    const val KEY_F5  = 0x3E
    const val KEY_F6  = 0x3F
    const val KEY_F7  = 0x40
    const val KEY_F8  = 0x41
    const val KEY_F9  = 0x42
    const val KEY_F10 = 0x43
    const val KEY_F11 = 0x44
    const val KEY_F12 = 0x45

    // Special characters (requires shift)
    const val KEY_MINUS       = 0x2D  // -
    const val KEY_EQUAL       = 0x2E  // =
    const val KEY_LEFT_BRACE  = 0x2F  // [
    const val KEY_RIGHT_BRACE = 0x30  // ]
    const val KEY_BACKSLASH   = 0x31  // \
    const val KEY_SEMICOLON   = 0x33  // ;
    const val KEY_QUOTE       = 0x34  // '
    const val KEY_TILDE       = 0x35  // `
    const val KEY_COMMA       = 0x36  // ,
    const val KEY_PERIOD      = 0x37  // .
    const val KEY_SLASH       = 0x38  // /

    /**
     * Convert a character to its corresponding HID keycode and modifier state.
     * Returns a Pair of (keycode, needsShift)
     */
    fun charToKeyCode(char: Char): Pair<Int, Boolean> {
        return when (char) {
            // Lowercase letters
            in 'a'..'z' -> {
                val keyCode = KEY_A + (char - 'a')
                keyCode to false
            }
            // Uppercase letters
            in 'A'..'Z' -> {
                val keyCode = KEY_A + (char - 'A')
                keyCode to true
            }
            // Numbers
            in '0'..'9' -> {
                if (char == '0') KEY_0 to false
                else (KEY_1 + (char - '1')) to false
            }
            // Special characters
            ' ' -> KEY_SPACE to false
            '\n' -> KEY_ENTER to false
            '\t' -> KEY_TAB to false
            '-' -> KEY_MINUS to false
            '=' -> KEY_EQUAL to false
            '[' -> KEY_LEFT_BRACE to false
            ']' -> KEY_RIGHT_BRACE to false
            '\\' -> KEY_BACKSLASH to false
            ';' -> KEY_SEMICOLON to false
            '\'' -> KEY_QUOTE to false
            '`' -> KEY_TILDE to false
            ',' -> KEY_COMMA to false
            '.' -> KEY_PERIOD to false
            '/' -> KEY_SLASH to false
            // Shifted special characters
            '!' -> KEY_1 to true
            '@' -> KEY_2 to true
            '#' -> KEY_3 to true
            '$' -> KEY_4 to true
            '%' -> KEY_5 to true
            '^' -> KEY_6 to true
            '&' -> KEY_7 to true
            '*' -> KEY_8 to true
            '(' -> KEY_9 to true
            ')' -> KEY_0 to true
            '_' -> KEY_MINUS to true
            '+' -> KEY_EQUAL to true
            '{' -> KEY_LEFT_BRACE to true
            '}' -> KEY_RIGHT_BRACE to true
            '|' -> KEY_BACKSLASH to true
            ':' -> KEY_SEMICOLON to true
            '"' -> KEY_QUOTE to true
            '~' -> KEY_TILDE to true
            '<' -> KEY_COMMA to true
            '>' -> KEY_PERIOD to true
            '?' -> KEY_SLASH to true
            else -> KEY_SPACE to false // Unknown character
        }
    }
}