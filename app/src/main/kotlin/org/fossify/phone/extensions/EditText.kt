package org.fossify.phone.extensions

import android.text.InputFilter
import android.view.KeyEvent
import android.widget.EditText

private const val ARABIC_INDIC_ZERO = 0x0660
private const val ARABIC_INDIC_NINE = 0x0669
private const val EXTENDED_ARABIC_INDIC_ZERO = 0x06F0
private const val EXTENDED_ARABIC_INDIC_NINE = 0x06F9

fun EditText.addCharacter(char: Char) {
    dispatchKeyEvent(getKeyEvent(getCharKeyCode(char)))
}

fun EditText.getKeyEvent(keyCode: Int) = KeyEvent(0, 0, KeyEvent.ACTION_DOWN, keyCode, 0)

private fun getCharKeyCode(char: Char) = when (char) {
    '0' -> KeyEvent.KEYCODE_0
    '1' -> KeyEvent.KEYCODE_1
    '2' -> KeyEvent.KEYCODE_2
    '3' -> KeyEvent.KEYCODE_3
    '4' -> KeyEvent.KEYCODE_4
    '5' -> KeyEvent.KEYCODE_5
    '6' -> KeyEvent.KEYCODE_6
    '7' -> KeyEvent.KEYCODE_7
    '8' -> KeyEvent.KEYCODE_8
    '9' -> KeyEvent.KEYCODE_9
    '*' -> KeyEvent.KEYCODE_STAR
    '+' -> KeyEvent.KEYCODE_PLUS
    else -> KeyEvent.KEYCODE_POUND
}

fun EditText.disableKeyboard() {
    showSoftInputOnFocus = false
}

/**
 * Normalizes Arabic-Indic (U+0660..U+0669) and Extended Arabic-Indic / Persian
 * (U+06F0..U+06F9) digits to ASCII 0-9 as characters are entered or pasted.
 *
 * This filter runs before the key listener installed by inputType="phone"
 * (DialerKeyListener), which would otherwise silently drop those characters
 * because they are not part of its accepted character set.
 */
fun EditText.normalizeArabicPersianDigits() {
    filters += InputFilter { source, start, end, _, _, _ ->
        var changed = false
        val builder = StringBuilder(end - start)
        for (i in start until end) {
            val char = source[i]
            val normalized = when (char.code) {
                in ARABIC_INDIC_ZERO..ARABIC_INDIC_NINE ->
                    '0' + (char.code - ARABIC_INDIC_ZERO)

                in EXTENDED_ARABIC_INDIC_ZERO..EXTENDED_ARABIC_INDIC_NINE ->
                    '0' + (char.code - EXTENDED_ARABIC_INDIC_ZERO)

                else -> char
            }
            if (normalized != char) {
                changed = true
            }
            builder.append(normalized)
        }
        if (changed) builder else null
    }
}
