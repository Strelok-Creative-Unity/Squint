package mod.squint.config

import net.minecraft.resources.ResourceLocation

data class AdaptiveFpsConfig(
    val enabled: Boolean = true,
    val targetFps: Int = 60,
    val reductionPercent: Int = 10,
    val reductionStepIntervalSeconds: Int = 1,
    val recoveryIntervalSeconds: Int = 30,
    val recoveryGraceSeconds: Int = 2,
)

data class CategoryDistances(
    val sign: Int = 128,
    val hangingSign: Int = 128,
    val chest: Int = 96,
    val enderChest: Int = 96,
    val banner: Int = 160,
    val skull: Int = 96,
    val other: Int = 96,
) {
    fun distanceFor(category: BeCategory): Int =
        when (category) {
            BeCategory.SIGN -> sign
            BeCategory.HANGING_SIGN -> hangingSign
            BeCategory.CHEST -> chest
            BeCategory.ENDER_CHEST -> enderChest
            BeCategory.BANNER -> banner
            BeCategory.SKULL -> skull
            BeCategory.OTHER -> other
        }
}

data class SquintConfig(
    val enabled: Boolean = true,
    val disableDistanceLimit: Boolean = false,
    val extendEntityRenderDistance: Boolean = true,
    val globalMultiplier: Double = 1.0,
    val debugOverlay: Boolean = false,
    val signTextDistance: Int = 128,
    val maxConcurrentRenders: Int = 512,
    val distances: CategoryDistances = CategoryDistances(),
    val entityDistances: EntityCategoryDistances = EntityCategoryDistances(),
    val entityConcurrentLimits: EntityCategoryConcurrentLimits = EntityCategoryConcurrentLimits(),
    val adaptiveFps: AdaptiveFpsConfig = AdaptiveFpsConfig(),
    val overrides: Map<String, Int> = emptyMap(),
) {
    fun distanceFor(
        category: BeCategory,
        typeId: ResourceLocation?,
    ): Int {
        if (typeId != null) {
            overrides[typeId.toString()]?.let { return it.coerceAtLeast(0) }
        }
        return distances.distanceFor(category).coerceAtLeast(0)
    }
}
