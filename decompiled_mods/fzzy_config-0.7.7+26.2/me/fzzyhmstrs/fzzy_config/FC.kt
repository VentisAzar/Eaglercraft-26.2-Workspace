package me.fzzyhmstrs.fzzy_config

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.networking.NetworkEvents
import me.fzzyhmstrs.fzzy_config.util.platform.impl.PlatformUtils
import net.fabricmc.api.ModInitializer
import org.jetbrains.annotations.ApiStatus.Internal
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@Internal
public object FC : ModInitializer {
   internal const val MOD_ID: String = "fzzy_config"
   internal final val LOGGER: Logger
   internal final val DEVLOG: Logger = ConfigApi.platform().devLogger("fzzy_config")

   public open fun onInitialize() {
      NetworkEvents.INSTANCE.registerServer()
      PlatformUtils.INSTANCE.registerCommands()
   }

   @JvmStatic
   fun {
      val var10000: Logger = LoggerFactory.getLogger("fzzy_config")
      LOGGER = var10000
   }
}
