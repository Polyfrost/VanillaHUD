plugins {
    id("dev.kikugie.stonecutter")
    id("org.polyfrost.mod.root")
}

stonecutter active "26.4-fabric" /* [SC] DO NOT EDIT */

polyfrost {
    replacements {
        classTweakerNamed()
    }
    format { ratchetFrom = "origin/main" }
}

stonecutter parameters {
    constants["skyblock"] = eval(current.version, ">= 26.1")

    replacements {
        string(eval(current.version, ">= 1.21.6") || eval(current.version, "= 1.8.9")) {
            replace("pushPose", "pushMatrix")
            replace("popPose", "popMatrix")
        }

        string(eval(current.version, ">= 1.21.11")) {
            replace("ResourceLocation", "Identifier")
        }

        string(eval(current.version, ">= 26")) {
            replace("net.minecraft.client.gui.GuiGraphics", "net.minecraft.client.gui.GuiGraphicsExtractor")
            replace("GuiGraphics", "GuiGraphicsExtractor")
        }

        string(eval(current.version, ">= 26.2")) {
            replace("ContextualBarRenderer", "ContextualBar")
        }

        // RenderPipeline lives in renderpearl only on 26.3
        string(eval(current.version, "= 26.3")) {
            replace("com.mojang.blaze3d.pipeline.RenderPipeline", "com.mojang.renderpearl.api.pipeline.RenderPipeline")
            replace("com/mojang/blaze3d/pipeline/RenderPipeline", "com/mojang/renderpearl/api/pipeline/RenderPipeline")
        }

        string(eval(current.version, ">= 26.3")) {
            replace("com.mojang.blaze3d.textures", "com.mojang.renderpearl.api.textures")
            replace("com/mojang/blaze3d/textures", "com/mojang/renderpearl/api/textures")
        }
    }
}
