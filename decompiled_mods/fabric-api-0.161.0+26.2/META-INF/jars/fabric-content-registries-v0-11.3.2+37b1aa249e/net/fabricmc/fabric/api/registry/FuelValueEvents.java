package net.fabricmc.fabric.api.registry;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.block.entity.FuelValues.Builder;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface FuelValueEvents {
   Event<FuelValueEvents.BuildCallback> BUILD = EventFactory.createArrayBacked(FuelValueEvents.BuildCallback.class, listeners -> (builder, context) -> {
      for (FuelValueEvents.BuildCallback listener : listeners) {
         listener.build(builder, context);
      }
   });
   Event<FuelValueEvents.ExclusionsCallback> EXCLUSIONS = EventFactory.createArrayBacked(
      FuelValueEvents.ExclusionsCallback.class, listeners -> (builder, context) -> {
         for (FuelValueEvents.ExclusionsCallback listener : listeners) {
            listener.buildExclusions(builder, context);
         }
      }
   );

   @FunctionalInterface
   interface BuildCallback {
      void build(Builder var1, FuelValueEvents.Context var2);
   }

   @NonExtendable
   interface Context {
      int baseSmeltTime();

      Provider registries();

      FeatureFlagSet enabledFeatures();
   }

   @FunctionalInterface
   interface ExclusionsCallback {
      void buildExclusions(Builder var1, FuelValueEvents.Context var2);
   }
}
