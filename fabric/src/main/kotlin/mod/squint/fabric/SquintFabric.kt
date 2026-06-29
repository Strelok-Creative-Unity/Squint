package mod.squint.fabric

import mod.squint.Constants
import mod.squint.SquintCommon
import mod.squint.fabric.platform.FabricPlatformHelper
import mod.squint.platform.Services
import net.fabricmc.api.ClientModInitializer

class SquintFabric : ClientModInitializer {
    override fun onInitializeClient() {
        Services.register(FabricPlatformHelper())
        SquintCommon.init()
        Constants.LOG.info("Squint Fabric client initialized")
    }
}
