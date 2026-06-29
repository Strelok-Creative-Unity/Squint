package mod.squint.mixin

import mod.squint.render.EntityRenderDistanceService
import net.minecraft.world.entity.Entity
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

@Mixin(Entity::class)
abstract class EntityRenderDistanceMixin {
    @Inject(method = ["shouldRenderAtSqrDistance"], at = [At("HEAD")], cancellable = true)
    private fun onShouldRenderAtSqrDistance(
        distanceSqr: Double,
        ci: CallbackInfoReturnable<Boolean>,
    ) {
        val override = EntityRenderDistanceService.shouldRenderAtSqrDistance(this as Entity, distanceSqr)
        if (override != null) {
            ci.returnValue = override
        }
    }
}
