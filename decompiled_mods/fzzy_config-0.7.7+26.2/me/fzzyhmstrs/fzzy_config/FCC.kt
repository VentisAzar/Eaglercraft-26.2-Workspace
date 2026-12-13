package me.fzzyhmstrs.fzzy_config

import java.util.function.Consumer
import java.util.function.Function
import me.fzzyhmstrs.fzzy_config.networking.NetworkEventsClient
import net.fabricmc.api.ClientModInitializer
import org.jetbrains.annotations.ApiStatus.Internal

@Internal
public object FCC : ClientModInitializer {
   private final var scopeToOpen: String = ""
   private final var openRestartScreen: Boolean

   public open fun onInitializeClient() {
      NetworkEventsClient.INSTANCE.registerClient()
   }

   public fun openScopedScreen(scope: String) {
      scopeToOpen = scope
   }

   public fun withScope(consumer: Consumer<String>) {
      consumer.accept(scopeToOpen)
      scopeToOpen = ""
   }

   public fun openRestartScreen() {
      openRestartScreen = true
   }

   public fun withRestart(function: Function<Boolean, Boolean>) {
      val var10000: Any = function.apply(openRestartScreen)
      openRestartScreen = var10000 as java.lang.Boolean
   }
}
