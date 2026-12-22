package dev.deftu.textualizer.format

import dev.deftu.textualizer.Translator
import java.time.Duration
import kotlin.time.toKotlinDuration

@JvmOverloads
public fun Translator.relativeTime(offset: Duration, style: TimeStyle = TimeStyle.LONG): String {
    return relativeTime(offset.toKotlinDuration(), style)
}

@JvmOverloads
public fun Translator.duration(duration: Duration, style: TimeStyle = TimeStyle.LONG): String {
    return duration(duration.toKotlinDuration(), style)
}
