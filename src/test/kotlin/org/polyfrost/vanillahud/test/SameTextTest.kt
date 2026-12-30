package org.polyfrost.vanillahud.test

//? if > 1.8.9 {
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Style
import net.minecraft.util.FormattedCharSequence
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.gradle.test.TestBootstrap
import org.polyfrost.vanillahud.render.HudCapture

class SameTextTest {
    companion object {
        @JvmStatic
        @BeforeAll
        fun boot() {
            TestBootstrap.run()
        }
    }

    private val gray = Style.EMPTY.withColor(ChatFormatting.GRAY)
    private val green = Style.EMPTY.withColor(ChatFormatting.GREEN)

    private fun text(vararg parts: Pair<String, Style>): FormattedCharSequence =
        FormattedCharSequence.composite(parts.map { (s, style) -> FormattedCharSequence.forward(s, style) })

    private fun same(drawn: FormattedCharSequence, now: FormattedCharSequence): Boolean {
        val runs = HudCapture.StyleRuns()
        drawn.accept { _, style, codepoint -> runs.accept(style, codepoint) }
        return HudCapture.SameRuns.matches(runs.finish(), now)
    }

    @Test
    fun `text is only the same when every character and style is`() {
        val drawn = text("Coins: " to gray, "12😀" to green)
        assertTrue(same(drawn, text("Coins: " to gray, "12😀" to green)))
        assertTrue(same(drawn, text("Coi" to gray, "ns: " to gray, "12" to green, "😀" to green)))

        assertFalse(same(drawn, text("Coins: " to gray, "13😀" to green)))
        assertFalse(same(drawn, text("Coins: " to gray, "12😀" to gray)))
        assertFalse(same(drawn, text("Coins: 1" to gray, "2😀" to green)))
        assertFalse(same(drawn, text("Coins: " to gray, "12" to green)))
        assertFalse(same(drawn, text("Coins: " to gray, "12😀0" to green)))
        assertFalse(same(drawn, text("Coins: " to gray)))
        assertFalse(same(drawn, FormattedCharSequence.EMPTY))
        assertFalse(same(FormattedCharSequence.EMPTY, drawn))
    }
}
//?}
