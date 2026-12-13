package dev.architectury.event;

import dev.architectury.event.fabric.EventHandlerImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;

public final class EventHandler {
   private static boolean initialized = false;

   private EventHandler() {
   }

   public static void init() {
      if (!initialized) {
         initialized = true;
         if (Platform.getEnvironment() == Env.CLIENT) {
            ClientEventHandler.registerClient();
         }

         registerCommon();
         if (Platform.getEnvironment() == Env.SERVER) {
            registerServer();
         }
      }
   }

   @ExpectPlatform
   @Transformed
   private static void registerCommon() {
      EventHandlerImpl.registerCommon();
   }

   @ExpectPlatform
   @Transformed
   private static void registerServer() {
      EventHandlerImpl.registerServer();
   }
}
