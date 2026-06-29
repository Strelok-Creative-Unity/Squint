package mod.squint.performance

import mod.squint.categorization.EntityCategoryResolver
import mod.squint.config.ConfigManager
import mod.squint.config.EntityCategory
import net.minecraft.world.entity.Entity
import java.util.EnumMap

object ConcurrentEntityRenderLimiter {
    private const val MAX_CANDIDATES = 4096

    private val lastPassCandidates = EnumMap<EntityCategory, LinkedHashMap<Int, Double>>(EntityCategory::class.java)
    private val allowed = EnumMap<EntityCategory, LinkedHashSet<Int>>(EntityCategory::class.java)
    private val warmedUp = EnumMap<EntityCategory, Boolean>(EntityCategory::class.java)
    private val lastFrameRendered = EnumMap<EntityCategory, Int>(EntityCategory::class.java)
    private val lastFrameDemand = EnumMap<EntityCategory, Int>(EntityCategory::class.java)

    init {
        for (category in EntityCategory.entries) {
            lastPassCandidates[category] = linkedMapOf()
            allowed[category] = linkedSetOf()
            warmedUp[category] = false
            lastFrameRendered[category] = 0
            lastFrameDemand[category] = 0
        }
    }

    fun lastFrameLoad(): Int = lastFrameDemand.values.sum()

    fun beginFrame() {
        if (!ConfigManager.config.enabled) {
            reset()
            return
        }

        for (category in EntityCategory.entries) {
            val candidates = lastPassCandidates.getValue(category)
            val selected = allowed.getValue(category)
            val warmed = warmedUp.getValue(category) == true
            lastFrameDemand[category] = candidates.size
            lastFrameRendered[category] =
                when {
                    warmed -> selected.size
                    candidates.isNotEmpty() -> candidates.size
                    else -> 0
                }

            val max = limitFor(category)
            selected.clear()
            if (max > 0 && candidates.isNotEmpty()) {
                selected.addAll(selectClosest(candidates, max))
                warmedUp[category] = true
            }
            candidates.clear()
        }
    }

    fun reset() {
        for (category in EntityCategory.entries) {
            lastPassCandidates.getValue(category).clear()
            allowed.getValue(category).clear()
            warmedUp[category] = false
            lastFrameRendered[category] = 0
            lastFrameDemand[category] = 0
        }
    }

    fun tryAcquire(
        entity: Entity,
        distanceSqr: Double,
    ): Boolean {
        if (!ConfigManager.config.enabled) {
            return true
        }

        val category = EntityCategoryResolver.resolve(entity)
        val max = limitFor(category)
        if (max <= 0) {
            return true
        }

        lastPassCandidates.getValue(category)[entity.id] = distanceSqr
        trimCandidatesIfNeeded(category, max)

        if (warmedUp.getValue(category) != true) {
            return true
        }

        return entity.id in allowed.getValue(category)
    }

    fun isAnyCategoryAtEffectiveCap(): Boolean =
        EntityCategory.entries.any(::isCategoryAtEffectiveCap)

    private fun isCategoryAtEffectiveCap(category: EntityCategory): Boolean {
        val demand = lastFrameDemand.getValue(category)
        if (demand <= 0) {
            return false
        }
        val configLimit = ConfigManager.config.entityConcurrentLimits.limitFor(category)
        if (configLimit <= 0) {
            return false
        }
        val effective =
            FpsAdaptiveScaler.scaledConcurrentLimit(
                configLimit,
                demand,
            )
        return lastFrameRendered.getValue(category) >= effective
    }

    fun debugStates(): Map<EntityCategory, LimiterDebugState> =
        EntityCategory.entries.associateWith { category ->
            val configLimit = ConfigManager.config.entityConcurrentLimits.limitFor(category)
            val effectiveLimit = limitFor(category)
            val candidates = lastPassCandidates.getValue(category).size
            val warmed = warmedUp.getValue(category) == true
            val rendered =
                when {
                    effectiveLimit <= 0 -> candidates
                    !warmed -> candidates.coerceAtMost(effectiveLimit)
                    else -> allowed.getValue(category).size
                }
            LimiterDebugState(
                candidates = candidates,
                rendered = rendered,
                configLimit = configLimit,
                effectiveLimit = effectiveLimit,
            )
        }

    private fun limitFor(category: EntityCategory): Int =
        FpsAdaptiveScaler.scaledConcurrentLimit(
            ConfigManager.config.entityConcurrentLimits.limitFor(category),
            lastFrameDemand.getValue(category),
        )

    private fun selectClosest(
        candidates: Map<Int, Double>,
        max: Int,
    ): Set<Int> =
        candidates.entries
            .sortedWith(
                compareBy<Map.Entry<Int, Double>>({ it.value })
                    .thenBy { it.key },
            ).take(max)
            .map { it.key }
            .toSet()

    private fun trimCandidatesIfNeeded(
        category: EntityCategory,
        max: Int,
    ) {
        val candidates = lastPassCandidates.getValue(category)
        if (candidates.size <= MAX_CANDIDATES) {
            return
        }
        val keep = max.coerceAtLeast(256).coerceAtMost(MAX_CANDIDATES)
        val closest = selectClosest(candidates, keep)
        candidates.keys.retainAll(closest)
    }
}
