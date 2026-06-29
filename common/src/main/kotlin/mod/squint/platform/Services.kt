package mod.squint.platform

import mod.squint.Constants

object Services {
    private var platform: IPlatformHelper? = null

    val PLATFORM: IPlatformHelper
        get() = platform ?: error("Platform helper is not registered")

    fun register(helper: IPlatformHelper) {
        platform = helper
        Constants.LOG.info("Registered platform helper for ${helper.platformName}")
    }
}
