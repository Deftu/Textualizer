package dev.deftu.textualizer

/** Which version of a translation to use, such as `pets.female.one` for `pets`. */
internal data class Selection(val variant: String?, val count: Long?) {
    private companion object {
        val OTHER = PluralCategory.OTHER.key
    }

    /** The versions of [key] that fit in a language with [rule], the best one first. */
    fun keysOf(key: String, rule: PluralRule): List<String> {
        val variants = if (variant == null) emptyList() else listOf("$key.$variant", "$key.$OTHER")
        if (count == null) {
            return variants
        }

        // The forms of the key itself are for a language that has no variants.
        val forms = formsOf(count, rule)
        return (variants + key).flatMap { version -> forms.map { form -> "$version.$form" } }
    }

    private fun formsOf(count: Long, rule: PluralRule): List<String> {
        val form = rule.select(count).key
        return if (count == 0L) listOf(PluralCategory.ZERO.key, form, OTHER) else listOf(form, OTHER)
    }
}
