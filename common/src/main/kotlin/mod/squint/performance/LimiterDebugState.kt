package mod.squint.performance

data class LimiterDebugState(
    val candidates: Int,
    val rendered: Int,
    val configLimit: Int,
    val effectiveLimit: Int,
)
