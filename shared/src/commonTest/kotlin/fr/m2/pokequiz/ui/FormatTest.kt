package fr.m2.pokequiz.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class FormatTest {
    @Test
    fun zeroIsFormattedWithTwoDigitSeconds() {
        assertEquals("0:00", formatDuration(Duration.ZERO))
    }

    @Test
    fun secondsArePaddedAndMinutesAreNot() {
        assertEquals("1:05", formatDuration(65.seconds))
        assertEquals("12:30", formatDuration(750.seconds))
    }
}
