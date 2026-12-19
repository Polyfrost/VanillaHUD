package org.polyfrost.vanillahud.render

// the bodies only satisfy javac, which sees this interface on SpriteContents through the class tweaker
interface AnimatedSprite {
    fun `vanillahud$animation`(): Any? = null
    fun `vanillahud$animationState`(): Any? = null
}
