package mod.squint.performance

import mod.squint.config.ConfigManager
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3

object ConcurrentRenderLimiter {
    private const val MAX_CANDIDATES = 4096

    private val lastPassCandidates = LinkedHashMap<BlockPos, Double>()
    private val allowed = LinkedHashSet<BlockPos>()
    private var hasSelection = false
    private var lastFrameRendered = 0
    private var lastFrameDemand = 0

    fun lastFrameLoad(): Int = lastFrameDemand

    fun beginFrame() {
        if (!ConfigManager.config.enabled) {
            reset()
            return
        }

        lastFrameDemand = lastPassCandidates.size
        lastFrameRendered =
            when {
                hasSelection -> allowed.size
                lastPassCandidates.isNotEmpty() -> lastPassCandidates.size
                else -> 0
            }

        val max =
            FpsAdaptiveScaler.scaledConcurrentLimit(
                ConfigManager.config.maxConcurrentRenders,
                lastFrameDemand,
            )
        allowed.clear()
        if (max > 0 && lastPassCandidates.isNotEmpty()) {
            allowed.addAll(selectClosest(lastPassCandidates, max))
            hasSelection = true
        }
        lastPassCandidates.clear()
    }

    fun reset() {
        lastPassCandidates.clear()
        allowed.clear()
        hasSelection = false
        lastFrameRendered = 0
        lastFrameDemand = 0
    }

    fun tryAcquire(
        blockPos: BlockPos,
        distanceSqr: Double,
    ): Boolean {
        if (!ConfigManager.config.enabled) {
            return true
        }

        val max =
            FpsAdaptiveScaler.scaledConcurrentLimit(
                ConfigManager.config.maxConcurrentRenders,
                lastFrameDemand,
            )
        if (max <= 0) {
            return true
        }

        lastPassCandidates[blockPos] = distanceSqr
        trimCandidatesIfNeeded(max)

        if (!hasSelection) {
            return true
        }

        return blockPos in allowed
    }

    fun isAtEffectiveCap(): Boolean {
        if (lastFrameDemand <= 0) {
            return false
        }
        val configLimit = ConfigManager.config.maxConcurrentRenders
        if (configLimit <= 0) {
            return false
        }
        val effective =
            FpsAdaptiveScaler.scaledConcurrentLimit(
                configLimit,
                lastFrameDemand,
            )
        return lastFrameRendered >= effective
    }

    fun debugState(): LimiterDebugState {
        val configLimit = ConfigManager.config.maxConcurrentRenders
        val effectiveLimit =
            FpsAdaptiveScaler.scaledConcurrentLimit(
                configLimit,
                lastFrameDemand,
            )
        val candidates = lastPassCandidates.size
        val rendered =
            when {
                effectiveLimit <= 0 -> candidates
                !hasSelection -> candidates.coerceAtMost(effectiveLimit)
                else -> allowed.size
            }
        return LimiterDebugState(
            candidates = candidates,
            rendered = rendered,
            configLimit = configLimit,
            effectiveLimit = effectiveLimit,
        )
    }

    private fun selectClosest(
        candidates: Map<BlockPos, Double>,
        max: Int,
    ): Set<BlockPos> =
        candidates.entries
            .sortedWith(
                compareBy<Map.Entry<BlockPos, Double>>({ it.value })
                    .thenBy { it.key.asLong() },
            ).take(max)
            .map { it.key }
            .toSet()

    private fun trimCandidatesIfNeeded(max: Int) {
        if (lastPassCandidates.size <= MAX_CANDIDATES) {
            return
        }
        val keep = max.coerceAtLeast(256).coerceAtMost(MAX_CANDIDATES)
        val closest = selectClosest(lastPassCandidates, keep)
        lastPassCandidates.keys.retainAll(closest)
    }
}

internal fun BlockPos.distToCenterSqr(cameraPos: Vec3): Double {
    val dx = this.x + 0.5 - cameraPos.x
    val dy = this.y + 0.5 - cameraPos.y
    val dz = this.z + 0.5 - cameraPos.z
    return dx * dx + dy * dy + dz * dz
}
