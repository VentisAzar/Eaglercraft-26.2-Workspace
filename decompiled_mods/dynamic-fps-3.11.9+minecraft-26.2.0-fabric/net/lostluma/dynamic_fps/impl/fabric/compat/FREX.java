package net.lostluma.dynamic_fps.impl.fabric.compat;

import dynamic_fps.impl.DynamicFPSMod;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class FREX implements ClientModInitializer {
   private static final Set<Object> ACTIVE = ConcurrentHashMap.newKeySet();

   public static boolean isFlawlessFramesActive() {
      return !ACTIVE.isEmpty();
   }

   public void onInitializeClient() {
      Function<String, Consumer<Boolean>> provider = name -> {
         Object token = new Object();
         return active -> {
            if (active) {
               ACTIVE.add(token);
            } else {
               ACTIVE.remove(token);
            }

            DynamicFPSMod.onStatusChanged(false);
         };
      };
      FabricLoader.getInstance().getEntrypoints("frex_flawless_frames", Consumer.class).forEach(api -> api.accept(provider));
   }
}
