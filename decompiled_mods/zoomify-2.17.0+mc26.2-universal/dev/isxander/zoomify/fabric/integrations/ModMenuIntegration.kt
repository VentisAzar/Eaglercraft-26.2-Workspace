package dev.isxander.zoomify.fabric.integrations

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import dev.isxander.zoomify.config.SettingsGuiFactoryKt
import net.minecraft.client.gui.screens.Screen

public object ModMenuIntegration : ModMenuApi {
   public open fun getModConfigScreenFactory(): ConfigScreenFactory<*> {
      return { parent: Screen ->
         SettingsGuiFactoryKt.createSettingsGui(parent)
      }
   }
}
