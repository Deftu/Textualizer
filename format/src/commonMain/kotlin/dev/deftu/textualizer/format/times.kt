package dev.deftu.textualizer.format

import dev.deftu.textualizer.Translator
import kotlin.jvm.JvmOverloads
import kotlin.time.Duration

private const val DAYS_PER_WEEK = 7
private const val DAYS_PER_MONTH = 30
private const val DAYS_PER_YEAR = 365
private const val LAST_MONTH = 11L

/**
 * `5 minutes ago`, or `in 5 minutes` if [offset] is positive. Under a minute it is `now`.
 *
 * @throws IllegalArgumentException if [offset] is infinite.
 */
public fun Translator.relativeTime(offset: Duration, style: TimeStyle = TimeStyle.LONG): String {
    require(offset.isFinite()) { "The offset must be finite" }

    val formatter = TimeFormatter.of(language)
    val isFuture = offset.isPositive()
    return offset.absoluteValue.toComponents { days, hours, minutes, _, _ ->
        when {
            days >= DAYS_PER_YEAR -> formatter.relative(TimeUnit.YEAR, days / DAYS_PER_YEAR, isFuture, style)
            days >= DAYS_PER_MONTH -> {
                val months = (days / DAYS_PER_MONTH).coerceAtMost(LAST_MONTH)
                formatter.relative(TimeUnit.MONTH, months, isFuture, style)
            }

            days >= DAYS_PER_WEEK -> formatter.relative(TimeUnit.WEEK, days / DAYS_PER_WEEK, isFuture, style)
            days > 0 -> formatter.relative(TimeUnit.DAY, days, isFuture, style)
            hours > 0 -> formatter.relative(TimeUnit.HOUR, hours.toLong(), isFuture, style)
            minutes > 0 -> formatter.relative(TimeUnit.MINUTE, minutes.toLong(), isFuture, style)
            else -> formatter.now(style)
        }
    }
}

/** `yesterday`, `today` and `tomorrow` for -1, 0 and 1, and otherwise `3 days ago` or `in 3 days`. */
@JvmOverloads
public fun Translator.relativeDay(days: Int, style: TimeStyle = TimeStyle.LONG): String {
    return TimeFormatter.of(language).day(days, style)
}

/**
 * The largest unit of [duration] and the next smaller one, such as `2 hours, 5 minutes`. The sign is ignored.
 *
 * @throws IllegalArgumentException if [duration] is infinite.
 */
public fun Translator.duration(duration: Duration, style: TimeStyle = TimeStyle.LONG): String {
    require(duration.isFinite()) { "The duration must be finite" }

    val formatter = TimeFormatter.of(language)
    return duration.absoluteValue.toComponents { days, hours, minutes, seconds, _ ->
        when {
            days > 0 -> formatter.amounts(TimeUnit.DAY, days, TimeUnit.HOUR, hours, style)
            hours > 0 -> formatter.amounts(TimeUnit.HOUR, hours.toLong(), TimeUnit.MINUTE, minutes, style)
            minutes > 0 -> formatter.amounts(TimeUnit.MINUTE, minutes.toLong(), TimeUnit.SECOND, seconds, style)
            else -> formatter.amount(TimeUnit.SECOND, seconds.toLong(), style)
        }
    }
}

private fun TimeFormatter.amounts(
    unit: TimeUnit,
    count: Long,
    nextUnit: TimeUnit,
    nextCount: Int,
    style: TimeStyle
): String {
    val amount = amount(unit, count, style)
    return if (nextCount == 0) amount else join(amount, amount(nextUnit, nextCount.toLong(), style), style)
}
