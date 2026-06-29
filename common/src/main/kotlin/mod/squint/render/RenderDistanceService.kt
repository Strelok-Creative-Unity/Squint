package mod.squint.render

import mod.squint.categorization.BeCategoryResolver
import mod.squint.config.ConfigManager
import mod.squint.performance.ConcurrentRenderLimiter
import mod.squint.performance.distToCenterSqr
import mod.squint.platform.Services
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object RenderDistanceService {
    private const val VANILLA_DISTANCE = 64

    fun getRenderDistance(blockEntity: BlockEntity): Int {
        val config = ConfigManager.config
        if (!config.enabled) {
            return VANILLA_DISTANCE
        }
        if (config.disableDistanceLimit) {
            return chunkLoadedDistance(blockEntity.blockPos)
        }
        return scaledDistance(blockEntity)
    }

    fun isInRenderDistance(
        blockEntity: BlockEntity,
        cameraPos: Vec3,
    ): Boolean {
        val config = ConfigManager.config
        if (!config.enabled) {
            return vanillaDistanceCheck(blockEntity, cameraPos)
        }
        val inRange =
            if (config.disableDistanceLimit) {
                isWithinLoadedView(blockEntity, cameraPos)
            } else {
                val distance = scaledDistance(blockEntity)
                if (distance <= 0) {
                    false
                } else {
                    blockEntity.blockPos.distToCenterSqr(cameraPos) <= distance.toDouble() * distance
                }
            }
        if (!inRange) {
            return false
        }
        return ConcurrentRenderLimiter.tryAcquire(
            blockEntity.blockPos,
            blockEntity.blockPos.distToCenterSqr(cameraPos),
        )
    }

    fun isSignTextVisible(
        blockPos: BlockPos,
        cameraPos: Vec3,
    ): Boolean {
        val config = ConfigManager.config
        if (!config.enabled) {
            val distance = VANILLA_DISTANCE.toDouble()
            return blockPos.distToCenterSqr(cameraPos) <= distance * distance
        }
        val distance = effectiveSignTextDistance()
        if (distance <= 0) {
            return false
        }
        return blockPos.distToCenterSqr(cameraPos) <= distance.toDouble() * distance
    }

    private fun scaledDistance(blockEntity: BlockEntity): Int {
        val config = ConfigManager.config
        val category = BeCategoryResolver.resolve(blockEntity)
        val base = config.distanceFor(category, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.type))
        val scaled = base * config.globalMultiplier.coerceAtLeast(0.0)
        return scaled.toInt().coerceAtLeast(0)
    }

    private fun effectiveSignTextDistance(): Int {
        val config = ConfigManager.config
        val scaled =
            config.signTextDistance *
                config.globalMultiplier.coerceAtLeast(0.0)
        return scaled.toInt().coerceAtLeast(0)
    }

    fun loadedViewDistanceBlocks(blockPos: BlockPos): Int = chunkLoadedDistance(blockPos)

    private fun chunkLoadedDistance(blockPos: BlockPos): Int {
        val viewBlocks = Services.PLATFORM.clientViewDistanceBlocks().coerceAtLeast(VANILLA_DISTANCE)
        val dx = abs(blockPos.x - cameraBlockX())
        val dz = abs(blockPos.z - cameraBlockZ())
        val horizontal = max(dx, dz) + 16
        return min(viewBlocks, horizontal).coerceAtLeast(VANILLA_DISTANCE)
    }

    private fun isWithinLoadedView(
        blockEntity: BlockEntity,
        cameraPos: Vec3,
    ): Boolean {
        val level = blockEntity.level ?: return false
        if (!level.isLoaded(blockEntity.blockPos)) {
            return false
        }
        val maxDistance = chunkLoadedDistance(blockEntity.blockPos)
        return blockEntity.blockPos.distToCenterSqr(cameraPos) <= maxDistance.toDouble() * maxDistance
    }

    private fun vanillaDistanceCheck(
        blockEntity: BlockEntity,
        cameraPos: Vec3,
    ): Boolean {
        val distance = VANILLA_DISTANCE.toDouble()
        return blockEntity.blockPos.distToCenterSqr(cameraPos) <= distance * distance
    }

    private fun cameraBlockX(): Int {
        val minecraft = Minecraft.getInstance()
        return minecraft.gameRenderer.mainCamera.blockPosition.x
    }

    private fun cameraBlockZ(): Int {
        val minecraft = Minecraft.getInstance()
        return minecraft.gameRenderer.mainCamera.blockPosition.z
    }
}

