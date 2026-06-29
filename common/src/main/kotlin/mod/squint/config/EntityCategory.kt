package mod.squint.config

enum class EntityCategory {
    PAINTING,
    ITEM_FRAME,
    MOB,
    OTHER,
}

data class EntityCategoryDistances(
    val painting: Int = 128,
    val itemFrame: Int = 128,
    val mob: Int = 128,
    val other: Int = 96,
) {
    fun distanceFor(category: EntityCategory): Int =
        when (category) {
            EntityCategory.PAINTING -> painting
            EntityCategory.ITEM_FRAME -> itemFrame
            EntityCategory.MOB -> mob
            EntityCategory.OTHER -> other
        }
}

data class EntityCategoryConcurrentLimits(
    val mob: Int = 64,
    val painting: Int = 48,
    val itemFrame: Int = 48,
    val other: Int = 64,
) {
    fun limitFor(category: EntityCategory): Int =
        when (category) {
            EntityCategory.PAINTING -> painting
            EntityCategory.ITEM_FRAME -> itemFrame
            EntityCategory.MOB -> mob
            EntityCategory.OTHER -> other
        }
}
