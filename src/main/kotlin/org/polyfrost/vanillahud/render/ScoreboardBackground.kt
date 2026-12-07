package org.polyfrost.vanillahud.render

//? if > 1.8.9 {
import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
//? if >=26.4-alpha {
/*import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.texture.ExternalTextureProvider
import net.minecraft.client.renderer.texture.TextureResources
*///?} elif >=1.21.8 {
import net.minecraft.client.renderer.RenderPipelines
//?}
//? if <26.4-alpha
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.Identifier
import java.io.FileInputStream

object ScoreboardBackground {
    private val TEXTURE_ID: Identifier =
        Identifier.fromNamespaceAndPath("vanillahud", "scoreboard_background")

    private var loadedPath: String? = null
    private var loaded = false
    private var texWidth = 0
    private var texHeight = 0

    //? if >=26.4-alpha {
    /*// the game keeps no CPU copy of a texture, which HudCapture needs to record the background
    private var image: NativeImage? = null
    private var texture: TextureResources? = null

    fun image(id: Identifier): NativeImage? = if (id == TEXTURE_ID) image else null
    *///?}

    @JvmStatic
    fun render(graphics: GuiGraphicsExtractor, x0: Int, y0: Int, x1: Int, y1: Int, path: String?, mode: Int): Boolean {
        if (!ensureLoaded(path)) return false
        val w = x1 - x0
        val h = y1 - y0
        if (w <= 0 || h <= 0) return true
        val r = fit(mode, x0, y0, w, h, texWidth, texHeight)
        //? if >=1.21.8 {
        graphics.blit(
            //~ if >=26.4-alpha 'RenderPipelines.GUI_TEXTURED' -> 'GuiPipeline.TEXTURED'
            RenderPipelines.GUI_TEXTURED, TEXTURE_ID, r.x, r.y, r.u.toFloat(), r.v.toFloat(),
            r.w, r.h, r.uw, r.vh, texWidth, texHeight
        )
        //?} else {
        /*graphics.blit(TEXTURE_ID, r.x, r.y, r.w, r.h, r.u.toFloat(), r.v.toFloat(), r.uw, r.vh, texWidth, texHeight)
        *///?}
        return true
    }

    private fun ensureLoaded(path: String?): Boolean {
        if (path.isNullOrEmpty()) {
            loadedPath = path
            loaded = false
            return false
        }
        if (path == loadedPath) return loaded
        loadedPath = path
        loaded = false
        try {
            FileInputStream(path).use { `in` ->
                val image = NativeImage.read(`in`)
                texWidth = image.width
                texHeight = image.height
                //? if >=26.4-alpha {
                /*val texture = TextureResources.from2dImage({ "vanillahud/scoreboard_background" }, image)
                Minecraft.getInstance().textureManager.registerProvider(TEXTURE_ID, ExternalTextureProvider(texture))
                // replacing the provider doesn't free what the old one held
                this.texture?.close()
                this.image?.close()
                this.texture = texture
                this.image = image
                *///?} elif >=1.21.5 {
                val texture = DynamicTexture({ "vanillahud/scoreboard_background" }, image)
                Minecraft.getInstance().textureManager.register(TEXTURE_ID, texture)
                //?} else {
                /*val texture = DynamicTexture(image)
                Minecraft.getInstance().textureManager.register(TEXTURE_ID, texture)
                *///?}
                loaded = true
            }
        } catch (t: Throwable) {
            loaded = false
        }
        return loaded
    }
}
//?} else {
/*import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiElement
import net.minecraft.client.render.platform.GlStateManager
import net.minecraft.client.render.texture.DynamicTexture
import net.minecraft.resources.Identifier
import org.polyfrost.vanillahud.compat.GuiGraphicsExtractor
import java.io.File
import javax.imageio.ImageIO

object ScoreboardBackground {
    private val TEXTURE_ID: Identifier = Identifier("vanillahud", "scoreboard_background")

    private var loadedPath: String? = null
    private var loaded = false
    private var texWidth = 0
    private var texHeight = 0

    @JvmStatic
    fun render(graphics: GuiGraphicsExtractor, x0: Int, y0: Int, x1: Int, y1: Int, path: String?, mode: Int): Boolean {
        if (!ensureLoaded(path)) return false
        val w = x1 - x0
        val h = y1 - y0
        if (w <= 0 || h <= 0) return true
        val r = fit(mode, x0, y0, w, h, texWidth, texHeight)
        Minecraft.getInstance().textureManager.bind(TEXTURE_ID)
        GlStateManager.enableTexture()
        GlStateManager.enableBlend()
        GlStateManager.color4f(1f, 1f, 1f, 1f)
        GuiElement.drawTexture(
            r.x, r.y, r.u.toFloat(), r.v.toFloat(), r.uw, r.vh, r.w, r.h, texWidth.toFloat(), texHeight.toFloat()
        )
        GlStateManager.disableBlend()
        return true
    }

    private fun ensureLoaded(path: String?): Boolean {
        if (path.isNullOrEmpty()) {
            loadedPath = path
            loaded = false
            return false
        }
        if (path == loadedPath) return loaded
        loadedPath = path
        loaded = false
        try {
            // 1.8.9 has no NativeImage, and its DynamicTexture takes an AWT image directly
            val image = ImageIO.read(File(path)) ?: return false
            texWidth = image.width
            texHeight = image.height
            Minecraft.getInstance().textureManager.register(TEXTURE_ID, DynamicTexture(image))
            loaded = true
        } catch (t: Throwable) {
            loaded = false
        }
        return loaded
    }
}
*///?}
