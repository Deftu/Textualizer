@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.deftu.textualizer.download

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

internal external interface LocalStorage : JsAny {
    fun getItem(key: String): String?

    fun setItem(key: String, value: String)

    fun removeItem(key: String)
}

internal external val localStorage: LocalStorage
