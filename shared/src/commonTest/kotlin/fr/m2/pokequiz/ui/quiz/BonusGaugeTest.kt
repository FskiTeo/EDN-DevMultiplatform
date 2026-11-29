package fr.m2.pokequiz.ui.quiz

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class BonusGaugeTest {
    @Test
    fun gaugeIsFullAtStart() {
        assertEquals(1f, bonusRemaining(Duration.ZERO))
    }

    @Test
    fun gaugeIsHalfAtFiveSeconds() {
        assertEquals(0.5f, bonusRemaining(5.seconds))
    }

    @Test
    fun gaugeIsEmptyAfterTheBonusWindow() {
        assertEquals(0f, bonusRemaining(10.seconds))
        assertEquals(0f, bonusRemaining(30.seconds))
    }
}
