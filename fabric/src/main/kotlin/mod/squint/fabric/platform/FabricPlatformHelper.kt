package mod.squint.fabric.platform

import mod.squint.platform.IPlatformHelper
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import java.nio.file.Path

class FabricPlatformHelper : IPlatformHelper {
    override val platformName: String = "Fabric"

    override val configDirectory: Path = FabricLoader.getInstance().configDir

    override fun clientViewDistanceBlocks(): Int {
        val minecraft = Minecraft.getInstance()
        return minecraft.options.renderDistance().get() * 16
    }

    override fun registerClientTick(handler: Runnable) {
        ClientTickEvents.END_CLIENT_TICK.register {
            handler.run()
        }
    }

    override fun registerHudRender(handler: (GuiGraphics) -> Unit) {
        HudRenderCallback.EVENT.register { guiGraphics, _ ->
            handler(guiGraphics)
        }
    }
}
