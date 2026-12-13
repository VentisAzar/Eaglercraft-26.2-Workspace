package fuzs.forgeconfigapiport.fabric.api.v5;

import fuzs.forgeconfigapiport.fabric.impl.core.ModConfigEventsHelper;
import java.util.Objects;
import net.fabricmc.fabric.api.event.Event;
import net.neoforged.fml.config.ModConfig;

public final class ModConfigEvents {
   private ModConfigEvents() {
   }

   public static Event<ModConfigEvents.Loading> loading(String modId) {
      Objects.requireNonNull(modId, "mod id is null");
      return ModConfigEventsHelper.getLoadingEvent(modId);
   }

   public static Event<ModConfigEvents.Reloading> reloading(String modId) {
      Objects.requireNonNull(modId, "mod id is null");
      return ModConfigEventsHelper.getReloadingEvent(modId);
   }

   public static Event<ModConfigEvents.Unloading> unloading(String modId) {
      Objects.requireNonNull(modId, "mod id is null");
      return ModConfigEventsHelper.getUnloadingEvent(modId);
   }

   @FunctionalInterface
   public interface Loading {
      void onModConfigLoading(ModConfig var1);
   }

   @FunctionalInterface
   public interface Reloading {
      void onModConfigReloading(ModConfig var1);
   }

   @FunctionalInterface
   public interface Unloading {
      void onModConfigUnloading(ModConfig var1);
   }
}
