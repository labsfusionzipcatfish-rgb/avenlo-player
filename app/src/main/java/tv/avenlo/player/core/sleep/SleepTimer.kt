package tv.avenlo.player.core.sleep

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * App-wide sleep timer. When it runs out MainActivity stops playback and closes the app, so the TV
 * can fall back to its screensaver or standby. Lives only in memory: it is a "tonight" setting and
 * never survives an app restart.
 */
object SleepTimer {
    /** Choices offered in Settings and cycled by the player button, in minutes. 0 = off. */
    val OPTIONS: List<Int> = listOf(0, 15, 30, 45, 60, 90, 120)

    /** Wall-clock time (ms) the timer ends, or 0 when it is off. */
    private val _endsAt = MutableStateFlow(0L)
    val endsAt: StateFlow<Long> = _endsAt.asStateFlow()

    fun set(minutes: Int) {
        _endsAt.value = if (minutes <= 0) 0L else System.currentTimeMillis() + minutes * 60_000L
    }

    fun cancel() = set(0)

    /** Whole minutes left, rounded up; 0 when off. */
    fun remainingMinutes(now: Long = System.currentTimeMillis()): Int {
        val end = _endsAt.value
        if (end == 0L) return 0
        return ((end - now + 59_999L) / 60_000L).toInt().coerceAtLeast(0)
    }

    /** Player button: step to the next preset above the time left, wrapping back to off. */
    fun cycle() {
        val left = remainingMinutes()
        set(OPTIONS.firstOrNull { it > left } ?: 0)
    }
}
