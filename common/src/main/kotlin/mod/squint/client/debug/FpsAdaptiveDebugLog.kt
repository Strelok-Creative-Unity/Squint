package mod.squint.client.debug

import mod.squint.Constants
import mod.squint.config.ConfigManager
import mod.squint.config.EntityCategory
import mod.squint.performance.ConcurrentEntityRenderLimiter
import mod.squint.performance.ConcurrentRenderLimiter
import mod.squint.performance.FpsAdaptiveScaler

object FpsAdaptiveDebugLog {
    private fun enabled(): Boolean = ConfigManager.config.debugOverlay

    fun log(message: String) {
        if (enabled()) {
            Constants.LOG.info("[adaptive-fps] {}", message)
        }
    }

    fun logSample(
        action: String,
        fps: Double,
        targetFps: Int,
        totalDemand: Int,
        steps: Int,
        probing: Boolean,
        probeElapsedSeconds: Double? = null,
    ) {
        if (!enabled()) {
            return
        }
        val factor = FpsAdaptiveScaler.debugReductionFactor()
        val cutPercent = ((1.0 - factor) * 100.0).toInt()
        val probePart =
            when {
                probing && probeElapsedSeconds != null ->
                    " · probe ${"%.1f".format(probeElapsedSeconds)}s / ${ConfigManager.config.adaptiveFps.recoveryGraceSeconds}s"
                probing -> " · probe"
                else -> ""
            }
        log(
            "sample | $action | fps=${fps.toInt()}/$targetFps | demand=$totalDemand | steps=$steps | cut=${cutPercent}%$probePart",
        )
        logDemandBreakdown()
    }

    fun logReset(reason: String) {
        log("reset | $reason")
    }

    private fun logDemandBreakdown() {
        val be = ConcurrentRenderLimiter.debugState()
        log(
            "  BE rendered=${be.rendered} limit=${limitLabel(be.effectiveLimit, be.configLimit)} demandCand=${be.candidates}",
        )
        for (category in EntityCategory.entries) {
            val state = ConcurrentEntityRenderLimiter.debugStates().getValue(category)
            log(
                "  ${category.name} rendered=${state.rendered} limit=${limitLabel(state.effectiveLimit, state.configLimit)} demandCand=${state.candidates}",
            )
        }
    }

    private fun limitLabel(
        effective: Int,
        config: Int,
    ): String =
        when {
            config <= 0 -> "∞"
            effective == config -> config.toString()
            else -> "$effective (cfg $config)"
        }
}
