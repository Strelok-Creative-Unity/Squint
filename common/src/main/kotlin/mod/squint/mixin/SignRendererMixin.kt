package mod.squint.mixin

import com.mojang.blaze3d.vertex.PoseStack
import mod.squint.render.SignTextRenderGate
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.SignRenderer
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.entity.SignText
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(SignRenderer::class)
abstract class SignRendererMixin {
    @Inject(
        method = [
            "renderSignText(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/SignText;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIIZ)V",
        ],
        at = [At("HEAD")],
        cancellable = true,
    )
    private fun onRenderSignText(
        blockPos: BlockPos,
        @Suppress("UNUSED_PARAMETER") signText: SignText,
        @Suppress("UNUSED_PARAMETER") poseStack: PoseStack,
        @Suppress("UNUSED_PARAMETER") bufferSource: MultiBufferSource,
        @Suppress("UNUSED_PARAMETER") combinedLight: Int,
        @Suppress("UNUSED_PARAMETER") lineHeight: Int,
        @Suppress("UNUSED_PARAMETER") lineWidth: Int,
        @Suppress("UNUSED_PARAMETER") front: Boolean,
        ci: CallbackInfo,
    ) {
        if (!SignTextRenderGate.shouldRender(blockPos)) {
            ci.cancel()
        }
    }
}
