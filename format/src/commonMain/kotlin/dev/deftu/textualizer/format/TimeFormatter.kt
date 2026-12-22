package dev.deftu.textualizer.format

import dev.deftu.textualizer.Language
import dev.deftu.textualizer.Localization
import kotlin.math.abs

internal class TimeFormatter(private val localization: Localization) {
    companion object {
        private val FINDER = WordFinder("long.now", ::TimeFormatter)

        fun of(language: Language): TimeFormatter {
            return FINDER.find(language)
        }
    }

    fun now(style: TimeStyle): String {
        return localization.string(TimeKeys.of(style).now)
    }

    fun day(offset: Int, style: TimeStyle): String {
        val keys = TimeKeys.of(style)
        return when (offset) {
            -1 -> localization.string(keys.yesterday)
            0 -> localization.string(keys.today)
            1 -> localization.string(keys.tomorrow)
            else -> relative(TimeUnit.DAY, abs(offset.toLong()), offset > 0, style)
        }
    }

    fun relative(unit: TimeUnit, count: Long, isFuture: Boolean, style: TimeStyle): String {
        return localization.plural(TimeKeys.of(style).relative(unit, isFuture), count).string
    }

    fun amount(unit: TimeUnit, count: Long, style: TimeStyle): String {
        return localization.plural(TimeKeys.of(style).amount(unit), count).string
    }

    fun join(first: String, second: String, style: TimeStyle): String {
        return localization.string(TimeKeys.of(style).join, "first" to first, "second" to second)
    }
}
