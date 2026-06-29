package mod.squint.render

import mod.squint.categorization.EntityCategoryResolver
import mod.squint.config.ConfigManager
import mod.squint.platform.Services
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import kotlin.math.ceil

object EntityRenderDistanceService {
    fun shouldRenderAtSqrDistance(
        entity: Entity,
        distanceSqr: Double,
    ): Boolean? {
        if (!isActive()) {
            return null
        }

        val maxDist = maxRenderDistanceBlocks(entity)
        return distanceSqr <= maxDist * maxDist
    }

    fun shouldBypassFrustumCulling(
        entity: Entity,
        camX: Double,
        camY: Double,
        camZ: Double,
    ): Boolean {
        if (!isActive()) {
            return false
        }

        val config = ConfigManager.config
        if (config.disableDistanceLimit) {
            return isEntityWithinLoadedView(entity, camX, camY, camZ)
        }

        if (!config.extendEntityRenderDistance || !EntityCategoryResolver.isFlatDecoration(entity)) {
            return false
        }

        val dx = entity.x - camX
        val dy = entity.y - camY
        val dz = entity.z - camZ
        val distanceSqr = dx * dx + dy * dy + dz * dz
        val maxDist = maxRenderDistanceBlocks(entity)
        return distanceSqr <= maxDist * maxDist
    }

    fun extendedTrackingRangeChunks(
        type: EntityType<*>,
        vanillaChunks: Int,
    ): Int? {
        if (!isActive()) {
            return null
        }

        val config = ConfigManager.config
        val targetBlocks =
            if (config.disableDistanceLimit) {
                Services.PLATFORM.clientViewDistanceBlocks().toDouble()
            } else {
                trackingDistanceBlocks(type)
            }
        val targetChunks = ceil(targetBlocks / 16.0).toInt().coerceAtLeast(1)
        return targetChunks.coerceAtLeast(vanillaChunks)
    }

    private fun isActive(): Boolean {
        val config = ConfigManager.config
        return config.enabled && (config.extendEntityRenderDistance || config.disableDistanceLimit)
    }

    private fun maxRenderDistanceBlocks(entity: Entity): Double {
        val config = ConfigManager.config
        if (config.disableDistanceLimit) {
            return RenderDistanceService.loadedViewDistanceBlocks(entity.blockPosition()).toDouble()
        }
        return trackingDistanceBlocks(entity.type) * sizeMultiplier(entity)
    }

    private fun sizeMultiplier(entity: Entity): Double {
        if (EntityCategoryResolver.isFlatDecoration(entity)) {
            return 1.0
        }
        return entity.boundingBox.size.coerceAtLeast(1.0)
    }

    private fun trackingDistanceBlocks(type: EntityType<*>): Double {
        val config = ConfigManager.config
        val category = EntityCategoryResolver.resolve(type)
        val base = config.entityDistances.distanceFor(category)
        return base *
            config.globalMultiplier.coerceAtLeast(0.0)
    }

    private fun isEntityWithinLoadedView(
        entity: Entity,
        camX: Double,
        camY: Double,
        camZ: Double,
    ): Boolean {
        val level = entity.level() ?: return false
        if (!level.isLoaded(entity.blockPosition())) {
            return false
        }
        val dx = entity.x - camX
        val dy = entity.y - camY
        val dz = entity.z - camZ
        val distanceSqr = dx * dx + dy * dy + dz * dz
        val maxDistance = RenderDistanceService.loadedViewDistanceBlocks(entity.blockPosition())
        return distanceSqr <= maxDistance.toDouble() * maxDistance
    }
}
