package mod.squint.render

import mod.squint.performance.ConcurrentEntityRenderLimiter
import net.minecraft.world.entity.Entity

object EntityRenderGate {
    fun passesConcurrentLimit(
        entity: Entity,
        camX: Double,
        camY: Double,
        camZ: Double,
    ): Boolean {
        val dx = entity.x - camX
        val dy = entity.y - camY
        val dz = entity.z - camZ
        val distanceSqr = dx * dx + dy * dy + dz * dz
        return ConcurrentEntityRenderLimiter.tryAcquire(entity, distanceSqr)
    }
}
