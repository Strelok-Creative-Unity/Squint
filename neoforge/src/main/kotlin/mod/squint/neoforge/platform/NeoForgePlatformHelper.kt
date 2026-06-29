package mod.squint.neoforge.platform

import mod.squint.platform.IPlatformHelper
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.neoforged.fml.loading.FMLPaths
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.RenderGuiEvent
import net.neoforged.neoforge.common.NeoForge
import java.nio.file.Path

class NeoForgePlatformHelper : IPlatformHelper {
    override val platformName: String = "NeoForge"

    override val configDirectory: Path = FMLPaths.CONFIGDIR.get()

    override fun clientViewDistanceBlocks(): Int {
        val minecraft = Minecraft.getInstance()
        val options = minecraft.options
        return options.renderDistance().get() * 16
    }

    override fun registerClientTick(handler: Runnable) {
        NeoForge.EVENT_BUS.addListener { _: ClientTickEvent.Post ->
            handler.run()
        }
    }

    override fun registerHudRender(handler: (GuiGraphics) -> Unit) {
        NeoForge.EVENT_BUS.addListener { event: RenderGuiEvent.Post ->
            handler(event.guiGraphics)
        }
    }
}
