package dev.isxander.zoomify.fabric

import dev.isxander.zoomify.Zoomify
import dev.isxander.zoomify.platform.ZoomifyPlatform
import net.fabricmc.api.ClientModInitializer

public object ZoomifyBootstrap : ClientModInitializer {
   public open fun onInitializeClient() {
      ZoomifyPlatform.Companion.instance = FabricZoomifyPlatform.INSTANCE as ZoomifyPlatform
      Zoomify.INSTANCE.onInitializeClient(FabricZoomifyPlatform.INSTANCE)
   }
}
