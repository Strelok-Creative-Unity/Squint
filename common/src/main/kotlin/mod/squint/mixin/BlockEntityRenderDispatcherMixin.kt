package mod.squint.mixin

import mod.squint.config.ConfigManager
import mod.squint.render.RenderDistanceService
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.phys.Vec3
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Redirect

@Mixin(BlockEntityRenderDispatcher::class)
abstract class BlockEntityRenderDispatcherMixin {
    @Redirect(
        method = ["render"],
        at =
            At(
                value = "INVOKE",
                target =
                    "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;" +
                    "shouldRender(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/phys/Vec3;)Z",
            ),
    )
    private fun onShouldRender(
        renderer: BlockEntityRenderer<*>,
        blockEntity: BlockEntity,
        cameraPos: Vec3,
    ): Boolean {
        if (!ConfigManager.config.enabled) {
            @Suppress("UNCHECKED_CAST")
            return (renderer as BlockEntityRenderer<BlockEntity>).shouldRender(blockEntity, cameraPos)
        }
        return RenderDistanceService.isInRenderDistance(blockEntity, cameraPos)
    }
}
