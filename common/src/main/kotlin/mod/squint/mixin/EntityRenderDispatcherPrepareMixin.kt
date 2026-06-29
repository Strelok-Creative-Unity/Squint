package mod.squint.mixin

import mod.squint.performance.ConcurrentEntityRenderLimiter
import net.minecraft.client.Camera
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(EntityRenderDispatcher::class)
abstract class EntityRenderDispatcherPrepareMixin {
    @Inject(method = ["prepare"], at = [At("HEAD")])
    private fun onPrepare(
        @Suppress("UNUSED_PARAMETER") level: Level?,
        @Suppress("UNUSED_PARAMETER") camera: Camera?,
        @Suppress("UNUSED_PARAMETER") crosshairPickEntity: Entity?,
        @Suppress("UNUSED_PARAMETER") ci: CallbackInfo,
    ) {
        ConcurrentEntityRenderLimiter.beginFrame()
    }
}
