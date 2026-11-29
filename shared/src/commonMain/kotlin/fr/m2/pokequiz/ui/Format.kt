package fr.m2.pokequiz.ui

import kotlin.time.Duration

fun formatDuration(duration: Duration): String {
    val totalSeconds = duration.inWholeSeconds
    return "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"
}
