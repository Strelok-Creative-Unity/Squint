package mod.squint.client.debug

import mod.squint.config.ConfigManager
import mod.squint.config.EntityCategory
import mod.squint.performance.ConcurrentEntityRenderLimiter
import mod.squint.performance.ConcurrentRenderLimiter
import mod.squint.performance.FpsAdaptiveScaler
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component

object RenderDebugOverlay {
    fun render(guiGraphics: GuiGraphics) {
        val config = ConfigManager.config
        if (!config.enabled || !config.debugOverlay) {
            return
        }

        val minecraft = Minecraft.getInstance()
        if (minecraft.options.hideGui || minecraft.screen != null) {
            return
        }

        val font = minecraft.font
        var y = 4
        for (line in lines()) {
            guiGraphics.drawString(font, line, 4, y, 0xE0E0E0, true)
            y += font.lineHeight + 1
        }
    }

    private fun lines(): List<Component> {
        val be = ConcurrentRenderLimiter.debugState()
        val entityStates = ConcurrentEntityRenderLimiter.debugStates()
        val fps = FpsAdaptiveScaler.debugMeasuredFps().toInt()
        val target = ConfigManager.config.adaptiveFps.targetFps
        val steps = FpsAdaptiveScaler.debugReductionSteps()
        val factor = FpsAdaptiveScaler.debugReductionFactor()
        val load = FpsAdaptiveScaler.debugTotalLoad()
        val probing = if (FpsAdaptiveScaler.debugProbing()) " · probe" else ""

        return buildList {
            add(Component.literal("Squint"))
            add(limitLine("BE", be))
            add(limitLine("Mob", entityStates.getValue(EntityCategory.MOB)))
            add(limitLine("Paint", entityStates.getValue(EntityCategory.PAINTING)))
            add(limitLine("Frame", entityStates.getValue(EntityCategory.ITEM_FRAME)))
            add(limitLine("Ent+", entityStates.getValue(EntityCategory.OTHER)))
            add(Component.literal("FPS $fps / $target · load $load · cut ${(100 - factor * 100).toInt()}% ($steps)$probing"))
        }
    }

    private fun limitLine(
        label: String,
        state: mod.squint.performance.LimiterDebugState,
    ): Component {
        val limitText =
            if (state.effectiveLimit <= 0) {
                "${state.rendered} (∞)"
            } else {
                "${state.rendered}/${state.effectiveLimit}"
            }
        return Component.literal("$label $limitText · cand ${state.candidates}")
    }
}
