package mod.squint.mixin

import mod.squint.render.EntityRenderDistanceService
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

@Mixin(EntityType::class)
abstract class EntityTypeMixin<T : Entity> {
    @Inject(method = ["clientTrackingRange"], at = [At("RETURN")], cancellable = true)
    private fun onClientTrackingRange(ci: CallbackInfoReturnable<Int>) {
        @Suppress("UNCHECKED_CAST")
        val type = this as EntityType<T>
        val extended = EntityRenderDistanceService.extendedTrackingRangeChunks(type, ci.returnValue)
        if (extended != null) {
            ci.returnValue = extended
        }
    }
}
