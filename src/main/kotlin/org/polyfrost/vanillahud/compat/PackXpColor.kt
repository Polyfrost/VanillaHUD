package org.polyfrost.vanillahud.compat

import net.fabricmc.loader.api.FabricLoader
//? if > 1.8.9 {
import org.apache.logging.log4j.LogManager
import java.lang.invoke.MethodHandles
//?} else {
/*import dev.rdh.cera.ext.CeraMinecraftExtension
import net.minecraft.client.Minecraft
*///?}

object PackXpColor {
    //? if > 1.8.9 {
    private val getXpBar = if (!FabricLoader.getInstance().isModLoaded("polytone")) null else runCatching {
        val colors = Class.forName("net.mehvahdjukaar.polytone.Polytone").getField("COLORS").get(null)
        MethodHandles.publicLookup().unreflect(colors.javaClass.getMethod("getXpBar")).bindTo(colors)
    }.onFailure { LogManager.getLogger("VanillaHUD").warn("Could not read Polytone's experience level colour", it) }.getOrNull()

    val argb: Int? get() = (getXpBar?.invoke() as Int?)?.let { it or OPAQUE }
    //?} else {
    /*private val ceraLoaded = FabricLoader.getInstance().isModLoaded("cera")

    val argb: Int?
        get() = if (!ceraLoaded) null
        else (Minecraft.getInstance() as CeraMinecraftExtension).`cera$getCustomColors`().getExpBarTextColor(-1).takeIf { it != -1 }?.let { it or OPAQUE }
    *///?}

    private const val OPAQUE = 0xFF000000.toInt()
}
