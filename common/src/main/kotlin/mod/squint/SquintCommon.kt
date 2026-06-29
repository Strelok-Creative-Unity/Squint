package mod.squint

import mod.squint.client.config.SquintClothConfig
import mod.squint.client.debug.RenderDebugOverlay
import mod.squint.config.ConfigManager
import mod.squint.performance.ConcurrentEntityRenderLimiter
import mod.squint.performance.ConcurrentRenderLimiter
import mod.squint.performance.FpsAdaptiveScaler
import mod.squint.platform.Services

object SquintCommon {
    fun init() {
        ConfigManager.init()
        Services.PLATFORM.registerClientTick {
            ConfigManager.tickFileWatcher()
            SquintClothConfig.tickActiveUiSync()
            FpsAdaptiveScaler.tick(
                ConcurrentRenderLimiter.lastFrameLoad() + ConcurrentEntityRenderLimiter.lastFrameLoad(),
            )
        }
        Services.PLATFORM.registerHudRender(RenderDebugOverlay::render)
        Constants.LOG.info("Squint initialized on ${Services.PLATFORM.platformName}")
    }
}
