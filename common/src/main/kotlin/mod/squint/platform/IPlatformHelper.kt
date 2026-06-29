package mod.squint.platform

import net.minecraft.client.gui.GuiGraphics
import java.nio.file.Path

interface IPlatformHelper {
    val platformName: String

    val configDirectory: Path

    fun clientViewDistanceBlocks(): Int

    fun registerClientTick(handler: Runnable)

    fun registerHudRender(handler: (GuiGraphics) -> Unit)
}
