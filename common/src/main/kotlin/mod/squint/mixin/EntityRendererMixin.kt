package mod.squint.mixin

import mod.squint.render.EntityRenderDistanceService
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB
import net.minecraft.client.renderer.entity.EntityRenderer
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Redirect

@Mixin(EntityRenderer::class)
abstract class EntityRendererMixin<T : Entity> {
    @Redirect(
        method = ["shouldRender"],
        at =
            At(
                value = "INVOKE",
                target =
                    "Lnet/minecraft/client/renderer/culling/Frustum;" +
                    "isVisible(Lnet/minecraft/world/phys/AABB;)Z",
            ),
    )
    private fun onFrustumCheck(
        instance: Frustum,
        box: AABB,
        entity: T,
        @Suppress("UNUSED_PARAMETER") frustum: Frustum,
        camX: Double,
        camY: Double,
        camZ: Double,
    ): Boolean {
        if (instance.isVisible(box)) {
            return true
        }
        return EntityRenderDistanceService.shouldBypassFrustumCulling(entity, camX, camY, camZ)
    }
}
