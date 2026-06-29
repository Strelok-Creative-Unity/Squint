package mod.squint.mixin

import mod.squint.config.ConfigManager
import mod.squint.render.EntityRenderGate
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.world.entity.Entity
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Redirect

@Mixin(EntityRenderDispatcher::class)
abstract class EntityRenderDispatcherMixin {
    @Redirect(
        method = ["shouldRender"],
        at =
            At(
                value = "INVOKE",
                target =
                    "Lnet/minecraft/client/renderer/entity/EntityRenderer;" +
                    "shouldRender(Lnet/minecraft/world/entity/Entity;" +
                    "Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z",
            ),
    )
    private fun onShouldRender(
        renderer: EntityRenderer<*>,
        renderedEntity: Entity,
        instanceFrustum: Frustum,
        x: Double,
        y: Double,
        z: Double,
        entity: Entity,
        @Suppress("UNUSED_PARAMETER") frustum: Frustum,
        camX: Double,
        camY: Double,
        camZ: Double,
    ): Boolean {
        @Suppress("UNCHECKED_CAST")
        val typedRenderer = renderer as EntityRenderer<Entity>
        if (!typedRenderer.shouldRender(entity, instanceFrustum, x, y, z)) {
            return false
        }
        if (!ConfigManager.config.enabled) {
            return true
        }
        return EntityRenderGate.passesConcurrentLimit(entity, camX, camY, camZ)
    }
}
