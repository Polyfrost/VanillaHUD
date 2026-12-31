package org.polyfrost.vanillahud.test

//? if > 1.8.9 {
import com.mojang.blaze3d.audio.ListenerTransform
import net.minecraft.client.gui.components.SubtitleOverlay
import net.minecraft.world.phys.Vec3
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import org.polyfrost.gradle.test.TestBootstrap
import org.polyfrost.vanillahud.compat.OffWorldDemo
import org.polyfrost.vanillahud.util.DemoData

class OffWorldCaptionsTest {
    companion object {
        @JvmStatic
        @BeforeAll
        fun boot() {
            TestBootstrap.run()
        }
    }

    @Test
    fun `off-world caption rows match the demo subtitles at the initial listener transform`() {
        val transform = ListenerTransform.INITIAL
        val subtitles = DemoData.demoSubtitles(transform.position(), transform.forward(), transform.right())
        val rows = DemoData.demoSubtitleRows()

        assertEquals(subtitles.size, rows.size)
        assertEquals(rows.map { it.text }, DemoData.demoSubtitleTexts())

        for ((subtitle, row) in subtitles.zip(rows)) {
            assertEquals(subtitle.event.subtitle?.string, row.text.string)
            val delta = Vec3(subtitle.sound.x, subtitle.sound.y, subtitle.sound.z)
                .subtract(transform.position())
                .normalize()
            val inFront = transform.forward().dot(delta) > 0.5
            val rightDot = transform.right().dot(delta)
            val expectedArrow = when {
                inFront -> ""
                rightDot > 0.0 -> ">"
                rightDot < 0.0 -> "<"
                else -> ""
            }
            assertEquals(expectedArrow, row.arrow, row.text.string)
        }
    }

    @Test
    fun `the off-world demo does not invoke SubtitleOverlay and its Fabric HUD layers`() {
        val subtitleOverlay = Type.getInternalName(SubtitleOverlay::class.java)
        var callsSubtitleOverlay = false
        val stream = requireNotNull(OffWorldDemo::class.java.getResourceAsStream("OffWorldDemo.class"))
        stream.use { input ->
            ClassReader(input).accept(object : ClassVisitor(Opcodes.ASM9) {
                override fun visitMethod(
                    access: Int,
                    name: String?,
                    descriptor: String?,
                    signature: String?,
                    exceptions: Array<out String>?,
                ): MethodVisitor = object : MethodVisitor(Opcodes.ASM9) {
                    override fun visitMethodInsn(
                        opcode: Int,
                        owner: String?,
                        insnName: String?,
                        insnDescriptor: String?,
                        isInterface: Boolean,
                    ) {
                        if (owner == subtitleOverlay) callsSubtitleOverlay = true
                    }
                }
            }, 0)
        }
        assertFalse(callsSubtitleOverlay, "calling SubtitleOverlay off-world runs Fabric's SUBTITLES/addLast HUD layers")
    }
}
//?}
