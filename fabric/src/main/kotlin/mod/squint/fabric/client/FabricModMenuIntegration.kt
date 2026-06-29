package mod.squint.fabric.client

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import mod.squint.client.config.SquintClothConfig
import net.minecraft.client.gui.screens.Screen

class FabricModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<Screen> =
        ConfigScreenFactory { parent -> SquintClothConfig.createScreen(parent) }
}
