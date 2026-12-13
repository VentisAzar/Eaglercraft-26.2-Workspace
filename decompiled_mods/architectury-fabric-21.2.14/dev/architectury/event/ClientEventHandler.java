package dev.architectury.event;

import dev.architectury.event.fabric.ClientEventHandlerImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;

public final class ClientEventHandler {
   private ClientEventHandler() {
   }

   @ExpectPlatform
   @Transformed
   public static void registerClient() {
      ClientEventHandlerImpl.registerClient();
   }
}
