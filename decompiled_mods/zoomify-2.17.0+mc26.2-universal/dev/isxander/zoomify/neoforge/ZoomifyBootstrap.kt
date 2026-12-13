package dev.isxander.zoomify.neoforge

import dev.isxander.zoomify.Zoomify
import dev.isxander.zoomify.config.SettingsGuiFactoryKt
import dev.isxander.zoomify.platform.ZoomifyPlatform
import net.minecraft.client.gui.screens.Screen
import net.neoforged.fml.ModContainer
import net.neoforged.fml.ModLoadingContext
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.client.gui.IConfigScreenFactory

@Mod("zoomify")
public object ZoomifyBootstrap {
   @JvmStatic
   fun `lambda$0$0`(var0: ModContainer, parent: Screen): Screen {
      SettingsGuiFactoryKt.createSettingsGui(parent)
   }

   @JvmStatic
   fun {
      ZoomifyPlatform.Companion.instance = NeoforgeZoomifyPlatform.INSTANCE as ZoomifyPlatform
      ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory::class.java, { 
         dev/isxander/zoomify/neoforge/ZoomifyBootstrap##Lambda_0_44()
      })
      Zoomify.INSTANCE.onInitializeClient(NeoforgeZoomifyPlatform.INSTANCE)
   }
}
