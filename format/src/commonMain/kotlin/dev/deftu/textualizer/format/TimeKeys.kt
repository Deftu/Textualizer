package dev.deftu.textualizer.format

/** Built once, so that no text has to put its key together. */
internal class TimeKeys private constructor(style: String) {
    companion object {
        private val LONG = TimeKeys("long")
        private val SHORT = TimeKeys("short")

        fun of(style: TimeStyle): TimeKeys {
            return if (style == TimeStyle.LONG) LONG else SHORT
        }
    }

    val now = "$style.now"
    val yesterday = "$style.yesterday"
    val today = "$style.today"
    val tomorrow = "$style.tomorrow"
    val join = "$style.join"

    private val amounts = TimeUnit.entries.map { unit -> "$style.${unit.name.lowercase()}" }
    private val past = amounts.map { key -> "$key.past" }
    private val future = amounts.map { key -> "$key.future" }

    fun amount(unit: TimeUnit): String {
        return amounts[unit.ordinal]
    }

    fun relative(unit: TimeUnit, isFuture: Boolean): String {
        return (if (isFuture) future else past)[unit.ordinal]
    }
}
