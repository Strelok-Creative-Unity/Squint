package mod.squint.performance

import mod.squint.client.debug.FpsAdaptiveDebugLog
import mod.squint.config.ConfigManager
import net.minecraft.client.Minecraft
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object FpsAdaptiveScaler {
    private const val SAMPLE_NANOS = 1_000_000_000L
    private const val FPS_MARGIN = 5
    private const val MAX_REDUCTION_STEPS = 15

    private var lastSampleNanos = System.nanoTime()
    private var lastRecoveryNanos = System.nanoTime()
    private var lastReductionNanos = System.nanoTime()
    private var probeStartNanos = 0L
    private var probing = false
    private var measuredFps = 60.0
    private var reductionSteps = 0
    private var lastTotalLoad = 0

    fun scaledConcurrentLimit(
        configLimit: Int,
        baselineLoad: Int,
    ): Int {
        if (configLimit <= 0) {
            return 0
        }
        val adaptive = ConfigManager.config.adaptiveFps
        if (!adaptive.enabled || reductionSteps <= 0) {
            return configLimit
        }
        if (baselineLoad <= 0) {
            return configLimit
        }

        val scaled = max(1, (configLimit * reductionFactor()).toInt())
        return min(configLimit, scaled)
    }

    fun reductionFactor(): Double {
        val percent = ConfigManager.config.adaptiveFps.reductionPercent.coerceIn(1, 90)
        val stepFactor = 1.0 - percent / 100.0
        return stepFactor.pow(reductionSteps.coerceAtMost(MAX_REDUCTION_STEPS).toDouble())
    }

    fun tick(totalRenderedLoad: Int) {
        val adaptive = ConfigManager.config.adaptiveFps
        if (!adaptive.enabled) {
            reset("adaptive disabled")
            return
        }

        lastTotalLoad = totalRenderedLoad
        updateMeasuredFps()

        val now = System.nanoTime()
        val elapsedSinceSample = now - lastSampleNanos
        if (elapsedSinceSample < SAMPLE_NANOS) {
            return
        }

        lastSampleNanos = now

        val graceNanos = adaptive.recoveryGraceSeconds.coerceIn(1, 10) * 1_000_000_000L
        val recoveryNanos = adaptive.recoveryIntervalSeconds.coerceAtLeast(5) * 1_000_000_000L
        val reductionIntervalNanos = adaptive.reductionStepIntervalSeconds.coerceAtLeast(1) * 1_000_000_000L
        val targetFps = adaptive.targetFps.coerceIn(1, 240)
        val underPressure =
            ConcurrentRenderLimiter.isAtEffectiveCap() ||
                ConcurrentEntityRenderLimiter.isAnyCategoryAtEffectiveCap()

        if (probing) {
            val probeElapsedSeconds = (now - probeStartNanos) / 1_000_000_000.0
            if (now - probeStartNanos >= graceNanos) {
                probing = false
                lastRecoveryNanos = now
                if (!fpsOk(targetFps) && totalRenderedLoad > 0) {
                    val before = reductionSteps
                    reductionSteps = min(reductionSteps + 1, MAX_REDUCTION_STEPS)
                    lastReductionNanos = now
                    FpsAdaptiveDebugLog.logSample(
                        action = "probe failed · steps $before->$reductionSteps (fps below target−$FPS_MARGIN)",
                        fps = measuredFps,
                        targetFps = targetFps,
                        totalDemand = totalRenderedLoad,
                        steps = reductionSteps,
                        probing = false,
                    )
                } else {
                    FpsAdaptiveDebugLog.logSample(
                        action = "probe ok · kept steps=$reductionSteps",
                        fps = measuredFps,
                        targetFps = targetFps,
                        totalDemand = totalRenderedLoad,
                        steps = reductionSteps,
                        probing = false,
                    )
                }
            } else {
                FpsAdaptiveDebugLog.logSample(
                    action = "probe waiting",
                    fps = measuredFps,
                    targetFps = targetFps,
                    totalDemand = totalRenderedLoad,
                    steps = reductionSteps,
                    probing = true,
                    probeElapsedSeconds = probeElapsedSeconds,
                )
            }
            return
        }

        if (now - lastRecoveryNanos >= recoveryNanos) {
            lastRecoveryNanos = now
            if (reductionSteps > 0 && fpsOk(targetFps)) {
                val before = reductionSteps
                reductionSteps--
                probing = true
                probeStartNanos = now
                FpsAdaptiveDebugLog.logSample(
                    action = "recovery try · steps $before->$reductionSteps · grace ${adaptive.recoveryGraceSeconds}s",
                    fps = measuredFps,
                    targetFps = targetFps,
                    totalDemand = totalRenderedLoad,
                    steps = reductionSteps,
                    probing = true,
                    probeElapsedSeconds = 0.0,
                )
            } else if (reductionSteps > 0) {
                FpsAdaptiveDebugLog.logSample(
                    action = "recovery skip · fps below target−$FPS_MARGIN",
                    fps = measuredFps,
                    targetFps = targetFps,
                    totalDemand = totalRenderedLoad,
                    steps = reductionSteps,
                    probing = false,
                )
            } else {
                FpsAdaptiveDebugLog.logSample(
                    action = "recovery skip · already at full limits",
                    fps = measuredFps,
                    targetFps = targetFps,
                    totalDemand = totalRenderedLoad,
                    steps = reductionSteps,
                    probing = false,
                )
            }
            return
        }

        if (
            !fpsOk(targetFps) &&
            totalRenderedLoad > 0 &&
            underPressure &&
            reductionSteps < MAX_REDUCTION_STEPS &&
            now - lastReductionNanos >= reductionIntervalNanos
        ) {
            val before = reductionSteps
            reductionSteps++
            lastReductionNanos = now
            FpsAdaptiveDebugLog.logSample(
                action = "reduce · steps $before->$reductionSteps (fps below target, at cap)",
                fps = measuredFps,
                targetFps = targetFps,
                totalDemand = totalRenderedLoad,
                steps = reductionSteps,
                probing = false,
            )
            return
        }

        val action =
            when {
                !fpsOk(targetFps) && totalRenderedLoad > 0 && !underPressure ->
                    "hold · fps below target, not render-capped"
                !fpsOk(targetFps) && totalRenderedLoad > 0 && reductionSteps >= MAX_REDUCTION_STEPS ->
                    "hold · fps below target, max steps reached"
                !fpsOk(targetFps) && totalRenderedLoad > 0 ->
                    "hold · fps below target, reduction cooldown"
                !fpsOk(targetFps) -> "hold · fps below target, no demand"
                else -> "hold · fps ok"
            }
        FpsAdaptiveDebugLog.logSample(
            action = action,
            fps = measuredFps,
            targetFps = targetFps,
            totalDemand = totalRenderedLoad,
            steps = reductionSteps,
            probing = false,
        )
    }

    fun reset(reason: String = "manual") {
        val hadState = reductionSteps > 0 || probing
        reductionSteps = 0
        probing = false
        measuredFps = 60.0
        lastTotalLoad = 0
        val now = System.nanoTime()
        lastSampleNanos = now
        lastRecoveryNanos = now
        lastReductionNanos = now
        probeStartNanos = now
        if (hadState) {
            FpsAdaptiveDebugLog.logReset(reason)
        }
    }

    fun debugMeasuredFps(): Double {
        updateMeasuredFps()
        return measuredFps
    }

    fun debugReductionSteps(): Int = reductionSteps

    fun debugReductionFactor(): Double =
        if (ConfigManager.config.adaptiveFps.enabled && reductionSteps > 0) {
            reductionFactor()
        } else {
            1.0
        }

    fun debugTotalLoad(): Int = lastTotalLoad

    fun debugProbing(): Boolean = probing

    private fun fpsOk(targetFps: Int): Boolean = measuredFps >= targetFps - FPS_MARGIN

    private fun updateMeasuredFps() {
        val minecraft = Minecraft.getInstance()
        val fps = minecraft.fps
        if (fps > 0) {
            measuredFps = fps.toDouble()
        }
    }
}
