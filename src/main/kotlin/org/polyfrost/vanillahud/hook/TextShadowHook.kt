package org.polyfrost.vanillahud.hook

object TextShadowHook {
    var depth: Int = 0
    var dropShadow: Boolean = false

    @JvmStatic
    fun push(shadow: Boolean) {
        depth++
        dropShadow = shadow
    }

    @JvmStatic
    fun pop() {
        if (depth > 0) depth--
    }

    @JvmStatic
    fun apply(original: Boolean): Boolean {
        return if (depth > 0) dropShadow else original
    }
}
