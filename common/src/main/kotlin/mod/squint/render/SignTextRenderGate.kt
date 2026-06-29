package mod.squint.render

import mod.squint.config.ConfigManager
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3

object SignTextRenderGate {
    fun shouldRender(blockPos: BlockPos): Boolean {
        val cameraPos = Minecraft.getInstance().gameRenderer.mainCamera.position
        return RenderDistanceService.isSignTextVisible(blockPos, cameraPos)
    }
}
