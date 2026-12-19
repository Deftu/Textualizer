package dev.deftu.textualizer.minecraft.platform

import dev.deftu.textile.StringVisitor
import dev.deftu.textile.TextStyle
import dev.deftu.textile.minecraft.platform.VanillaBackedTextContent
import dev.deftu.textile.minecraft.platform.asVanilla
import dev.deftu.textualizer.LocalizedTextContent
import net.minecraft.network.chat.Component as VanillaComponent

//? if >=1.20
import dev.deftu.textile.Text

internal class VanillaLocalizedTextContent(content: LocalizedTextContent) :
    LocalizedTextContent(content),
    VanillaBackedTextContent {
    override fun toVanillaComponent(): VanillaComponent {
        //? if >=1.20 {
        val translation = translation()
        // The client translates to its own language. That is wrong for a text in a fixed one, and it cannot
        // pick another version of the text.
        if (language == null && translation != null && translation.key == key) {
            val values = values
            val arguments = translation.names.map { name -> convert(values.getOrElse(name) { "{$name}" }) }.toTypedArray()
            return VanillaComponent.translatableWithFallback(key, VanillaFormat.write(translation), *arguments)
        }
        //?}

        return resolve().asVanilla()
    }

    override fun visit(visitor: StringVisitor.Plain) {
        super<LocalizedTextContent>.visit(visitor)
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        super<LocalizedTextContent>.visit(visitor, style)
    }

    //? if >=1.20 {
    private fun convert(argument: Any?): Any {
        return when (argument) {
            is Text -> argument.asVanilla()
            is Number, is Boolean -> argument
            else -> argument.toString()
        }
    }
    //?}
}
