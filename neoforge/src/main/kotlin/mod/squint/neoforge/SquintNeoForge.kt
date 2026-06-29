package mod.squint.neoforge

import mod.squint.Constants
import mod.squint.SquintCommon
import mod.squint.client.config.SquintClothConfig
import mod.squint.neoforge.platform.NeoForgePlatformHelper
import mod.squint.platform.Services
import net.neoforged.bus.api.IEventBus
import net.neoforged.api.distmarker.Dist
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.gui.IConfigScreenFactory

@Mod(value = Constants.MOD_ID, dist = [Dist.CLIENT])
class SquintNeoForge(
    modEventBus: IEventBus,
) {
    init {
        Services.register(NeoForgePlatformHelper())
        SquintCommon.init()

        modEventBus.addListener(::onClientSetup)
    }

    private fun onClientSetup(@Suppress("UNUSED_PARAMETER") event: FMLClientSetupEvent) {
        ModList.get().getModContainerById(Constants.MOD_ID).ifPresent { container ->
            container.registerExtensionPoint(IConfigScreenFactory::class.java) {
                IConfigScreenFactory { _, parent -> SquintClothConfig.createScreen(parent) }
            }
        }
    }
}
