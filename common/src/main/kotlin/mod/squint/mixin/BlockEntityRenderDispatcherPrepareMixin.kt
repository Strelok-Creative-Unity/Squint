package mod.squint.mixin

import mod.squint.performance.ConcurrentRenderLimiter
import net.minecraft.client.Camera
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(BlockEntityRenderDispatcher::class)
abstract class BlockEntityRenderDispatcherPrepareMixin {
    @Inject(method = ["prepare"], at = [At("HEAD")])
    private fun onPrepare(
        @Suppress("UNUSED_PARAMETER") level: Level?,
        @Suppress("UNUSED_PARAMETER") camera: Camera?,
        @Suppress("UNUSED_PARAMETER") hitResult: HitResult?,
        @Suppress("UNUSED_PARAMETER") ci: CallbackInfo,
    ) {
        ConcurrentRenderLimiter.beginFrame()
    }
}
